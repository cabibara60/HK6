package vn.edu.sporthub.service;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.sporthub.constant.enums.BookingStatus;
import vn.edu.sporthub.entity.*;
import vn.edu.sporthub.exception.ApiException;
import vn.edu.sporthub.repository.*;
import vn.edu.sporthub.security.AccountPrincipal;

// Service tạo mã VietQR và xử lý webhook/IPN thanh toán từ SePay.
@Service
@RequiredArgsConstructor
public class SepayService {
    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final Clock clock;

    @Value("${sepay.bank}")
    private String bank;
    @Value("${sepay.account}")
    private String account;
    @Value("${sepay.ipn-secret}")
    private String ipnSecret;
    // Kiểm tra đã cấu hình đủ thông tin SePay hay chưa.
    public boolean enabled() {
        return !bank.isBlank() && !account.isBlank() && !ipnSecret.isBlank();
    }

    // DTO thông tin chuyển khoản và URL ảnh mã QR.
    public record Checkout(String qrUrl, String bank, String account, BigDecimal amount, String description) {
    }

    // Chặn thu tiền mặt nếu đơn đang có hóa đơn SePay chờ thanh toán.
    void requireNoPending(Long id) {
        if (payments.findByBookingId(id).filter(p -> p.getCollectedAt() == null).isPresent())
            throw ApiException.conflict("SEPAY_PENDING", "Đơn đang chờ kết quả thanh toán SePay.");
    }

    // Tạo hóa đơn SePay và URL ảnh QR gọi sang dịch vụ VietQR.
    @Transactional
    public Checkout checkout(AccountPrincipal actor, Long id) {
        var booking = bookings.lockById(id).orElseThrow(ApiException::notFound);
        if (!booking.getCustomerId().equals(actor.id())) throw ApiException.notFound();
        requirePayable(booking);
        if (!enabled()) throw ApiException.badRequest("Chưa cấu hình SePay Sandbox.");
        if (payments.existsByBookingIdAndCollectedAtIsNotNull(id))
            throw ApiException.conflict("PAID", "Đơn đã thu tiền.");
        var payment = payments.findByBookingId(id)
                .orElseGet(() -> {
                    var created = payments.save(Payment.pendingSepay(booking));
                    created.assignSepayInvoice();
                    return created;
                });
        String invoice = payment.getInvoice();
        if (invoice == null || !invoice.matches("(?i)(sport[0-9]{8}|dh[0-9]{6,8})"))
            throw ApiException.conflict("SEPAY_OLD_ORDER", "Mã thanh toán cũ không hỗ trợ QR. Vui lòng liên hệ quản trị viên để xử lý đơn.");
        if (payment.getAmount().compareTo(booking.getTotalAmount()) != 0)
            throw ApiException.conflict("PAYMENT_CONFLICT", "Số tiền thanh toán không khớp với đơn.");
        String description = "Thanh toan don hang " + invoice;
        String qrUrl = "https://vietqr.app/img?bank=" + URLEncoder.encode(bank, StandardCharsets.UTF_8)
                + "&acc=" + URLEncoder.encode(account, StandardCharsets.UTF_8)
                + "&amount=" + booking.getTotalAmount().toBigIntegerExact()
                + "&des=" + URLEncoder.encode(description, StandardCharsets.UTF_8)
                + "&template=compact";
        return new Checkout(qrUrl, bank, account, booking.getTotalAmount(), description);
    }

    // Xác thực khóa API và xử lý thông báo thanh toán từ SePay.
    @Transactional
    public boolean receive(String authorization, String secretKey, JsonNode payload) {
        boolean bankTransfer = payload.has("transferType");
        String key = !bankTransfer && secretKey != null ? secretKey
                : (authorization != null && authorization.regionMatches(true, 0, "Apikey ", 0, 7)
                    ? authorization.substring(7).trim() : null);
        if (ipnSecret.isBlank() || key == null || !MessageDigest.isEqual(
                ipnSecret.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8)))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_IPN_KEY", "Sai khóa IPN.");

        if (bankTransfer) return receiveBankTransfer(payload);
        return receiveCheckoutNotification(payload);
    }

    // Xử lý webhook biến động số dư chuyển khoản ngân hàng.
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
        var payment = payments.findByInvoiceIgnoreCase(invoice).orElseThrow(ApiException::notFound);
        if (!matchesAmount(payload.path("transferAmount"), payment.getAmount())
                || payment.getAmount().compareTo(booking.getTotalAmount()) != 0)
            throw ApiException.badRequest("Số tiền chuyển khoản không khớp với đơn.");

        confirmPayment(booking, payment, "bank:" + transaction.longValue());
        return true;
    }

    // Xử lý thông báo Checkout IPN (ORDER_PAID / TRANSACTION_VOID) từ SePay.
    private boolean receiveCheckoutNotification(JsonNode payload) {
        var order = payload.path("order");
        var transaction = payload.path("transaction");
        String invoice = order.path("order_invoice_number").asText();
        var bookingId = payments.bookingIdForInvoice(invoice).orElseThrow(ApiException::notFound);
        var booking = bookings.lockById(bookingId).orElseThrow(ApiException::notFound);
        var payment = payments.findByInvoiceIgnoreCase(invoice).orElseThrow(ApiException::notFound);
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

    // Xác nhận hoàn tất thanh toán SePay (bỏ qua nếu gửi lặp cùng mã giao dịch).
    private void confirmPayment(Booking booking, Payment payment, String transactionId) {
        if (payment.getCollectedAt() != null
                && (payment.getCollectedBy() != null || transactionId.equals(payment.getTransactionId()))) return;
        if (payment.getCollectedAt() != null)
            throw ApiException.conflict("PAYMENT_CONFLICT", "Cần đối soát giao dịch.");
        requirePayable(booking);
        payment.confirmSepay(transactionId, clock.instant());
    }

    // Kiểm tra trạng thái đơn có cho phép thanh toán hay không.
    private static void requirePayable(Booking booking) {
        if (booking.getStatus() != BookingStatus.CONFIRMED && booking.getStatus() != BookingStatus.CHECKED_IN)
            throw ApiException.conflict("INVALID_STATE", "Trạng thái đơn không cho phép thanh toán.");
    }

    // So sánh số tiền từ payload JSON với số tiền của đơn.
    private static boolean matchesAmount(JsonNode value, BigDecimal expected) {
        try {
            return new BigDecimal(value.asText()).compareTo(expected) == 0;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }
}
