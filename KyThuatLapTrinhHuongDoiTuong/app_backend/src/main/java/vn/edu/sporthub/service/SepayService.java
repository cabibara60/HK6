package vn.edu.sporthub.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.util.*;
import java.util.stream.Collectors;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.sporthub.entity.*;
import vn.edu.sporthub.exception.ApiException;
import vn.edu.sporthub.repository.*;
import vn.edu.sporthub.security.AccountPrincipal;

@Service
@RequiredArgsConstructor
public class SepayService {
    private final JdbcTemplate db;
    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final Clock clock;

    @Value("${sepay.merchant-id}") private String merchant;
    @Value("${sepay.secret-key}") private String secret;
    @Value("${sepay.ipn-secret}") private String ipnSecret;
    @Value("${sepay.public-base-url}") private String baseUrl;

    public boolean enabled() {
        return !merchant.isBlank() && !secret.isBlank() && !ipnSecret.isBlank() && !baseUrl.isBlank();
    }

    public record Checkout(String action, Map<String,String> fields) {}

    void requireNoPending(Long id) {
        if (payments.findByBookingId(id).filter(p -> p.getCollectedAt() == null).isPresent())
            throw ApiException.conflict("SEPAY_PENDING", "Đơn đang chờ kết quả thanh toán SePay.");
    }

    @Transactional
    public Checkout checkout(AccountPrincipal actor, Long id) {
        var booking = bookings.lockById(id).orElseThrow(ApiException::notFound);
        if (!booking.getCustomerId().equals(actor.id())) throw ApiException.notFound();
        booking.require(BookingStatus.CHECKED_IN);
        if (!enabled()) throw ApiException.badRequest("Chưa cấu hình SePay Sandbox.");
        if (payments.existsByBookingIdAndCollectedAtIsNotNull(id)) throw ApiException.conflict("PAID", "Đơn đã thu tiền.");
        if (Boolean.TRUE.equals(db.queryForObject("select to_regclass('vnpay_attempts') is not null", Boolean.class)) && Boolean.TRUE.equals(db.queryForObject(
                "select exists(select 1 from vnpay_attempts where booking_id=? and status='PENDING')", Boolean.class, id)))
            throw ApiException.conflict("VNPAY_PENDING", "Đơn đang chờ kết quả VNPAY.");
        var payment = payments.findByBookingId(id)
                .orElseGet(() -> payments.save(Payment.pendingSepay(booking)));
        String invoice = payment.getInvoice();
        String back = baseUrl.replaceAll("/+$", "") + "/bookings/" + id + "?sepay=";
        var fields = new LinkedHashMap<String,String>();
        fields.put("order_amount", booking.getTotalAmount().toBigIntegerExact().toString());
        fields.put("merchant", merchant);
        fields.put("currency", "VND");
        fields.put("operation", "PURCHASE");
        fields.put("order_description", "Thanh toan don dat san " + id);
        fields.put("order_invoice_number", invoice);
        fields.put("customer_id", actor.id().toString());
        fields.put("payment_method", "BANK_TRANSFER");
        fields.put("success_url", back + "success");
        fields.put("error_url", back + "error");
        fields.put("cancel_url", back + "cancel");
        fields.put("signature", signature(fields));
        return new Checkout("https://pay-sandbox.sepay.vn/v1/checkout/init", fields);
    }

    private String signature(Map<String,String> fields) {
        String data = fields.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(","));
        try {
            var mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    @Transactional
    public boolean receive(String authorization, JsonNode payload) {
        String key = authorization != null && authorization.regionMatches(true, 0, "Apikey ", 0, 7)
                ? authorization.substring(7).trim() : null;
        if (ipnSecret.isBlank() || key == null || !MessageDigest.isEqual(
                ipnSecret.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8)))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_IPN_KEY", "Sai khóa IPN.");

        if (payload.has("transferType")) return receiveBankTransfer(payload);
        return receiveCheckoutNotification(payload);
    }

    private boolean receiveBankTransfer(JsonNode payload) {
        String direction = payload.path("transferType").asText();
        if ("out".equals(direction)) return false;
        var transaction = payload.path("id");
        if (!"in".equals(direction) || !transaction.isIntegralNumber()
                || !transaction.canConvertToLong() || transaction.longValue() <= 0)
            throw ApiException.badRequest("Giao dịch ngân hàng không hợp lệ.");

        String invoice = payload.path("code").asText("").trim();
        var bookingId = payments.bookingIdForInvoice(invoice);
        // Bank webhooks may include transfers unrelated to a SportHub invoice.
        if (bookingId.isEmpty()) return false;

        var booking = bookings.lockById(bookingId.get()).orElseThrow(ApiException::notFound);
        var payment = payments.findByInvoice(invoice).orElseThrow(ApiException::notFound);
        if (!matchesAmount(payload.path("transferAmount"), payment.getAmount())
                || payment.getAmount().compareTo(booking.getTotalAmount()) != 0)
            throw ApiException.badRequest("Số tiền chuyển khoản không khớp với đơn.");

        confirmPayment(booking, payment, "bank:" + transaction.longValue());
        return true;
    }

    private boolean receiveCheckoutNotification(JsonNode payload) {
        var order = payload.path("order");
        var transaction = payload.path("transaction");
        String invoice = order.path("order_invoice_number").asText();
        var bookingId = payments.bookingIdForInvoice(invoice).orElseThrow(ApiException::notFound);
        var booking = bookings.lockById(bookingId).orElseThrow(ApiException::notFound);
        var payment = payments.findByInvoice(invoice).orElseThrow(ApiException::notFound);
        var amount = payment.getAmount();
        if (!"VND".equals(order.path("order_currency").asText())
                || !matchesAmount(order.path("order_amount"), amount) || amount.compareTo(booking.getTotalAmount()) != 0)
            throw ApiException.badRequest("Số tiền hoặc loại tiền không khớp.");
        String event = payload.path("notification_type").asText();
        if ("TRANSACTION_VOID".equals(event)) {
            // A transaction may be voided while the invoice is still payable.
            // Release it only on a definitive cancellation of the unpaid order.
            if ((payment.getCollectedAt() == null) && "CANCELLED".equals(order.path("order_status").asText()))
                payments.delete(payment);
            else if ((payment.getCollectedAt() != null))
                throw ApiException.conflict("RECONCILE_VOID", "Cần đối soát giao dịch đã thu.");
            return true;
        }
        String transactionId = transaction.path("transaction_id").asText();
        if (!"ORDER_PAID".equals(event) || !"CAPTURED".equals(order.path("order_status").asText())
                || !"PAYMENT".equals(transaction.path("transaction_type").asText())
                || !"APPROVED".equals(transaction.path("transaction_status").asText())
                || !"VND".equals(transaction.path("transaction_currency").asText())
                || !matchesAmount(transaction.path("transaction_amount"), amount) || transactionId.isBlank())
            throw ApiException.badRequest("Thông báo không xác nhận giao dịch thành công.");
        confirmPayment(booking, payment, transactionId);
        return true;
    }

    private void confirmPayment(Booking booking, Payment payment, String transactionId) {
        if (payment.getCollectedAt() != null && transactionId.equals(payment.getTransactionId())) return;
        if (payment.getCollectedAt() != null)
            throw ApiException.conflict("PAYMENT_CONFLICT", "Cần đối soát giao dịch.");
        booking.require(BookingStatus.CHECKED_IN);
        payment.confirmSepay(transactionId, clock.instant());
    }

    private static boolean matchesAmount(JsonNode value, BigDecimal expected) {
        try {
            return new BigDecimal(value.asText()).compareTo(expected) == 0;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }
}
