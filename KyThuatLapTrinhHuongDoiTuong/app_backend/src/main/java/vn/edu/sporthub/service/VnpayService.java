package vn.edu.sporthub.service;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.sporthub.entity.*;
import vn.edu.sporthub.exception.ApiException;
import vn.edu.sporthub.repository.*;
import vn.edu.sporthub.security.AccountPrincipal;

@Service
@RequiredArgsConstructor
public class VnpayService {
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneId.of("Asia/Ho_Chi_Minh"));
    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final JdbcTemplate db;
    private final Clock clock;
    private final SepayService sepay;

    @Value("${VNPAY_TMN_CODE:}") private String terminal;
    @Value("${VNPAY_HASH_SECRET:}") private String secret;
    @Value("${VNPAY_PUBLIC_BASE_URL:}") private String baseUrl;

    public boolean enabled() {
        return !terminal.isBlank() && !secret.isBlank() && !baseUrl.isBlank();
    }

    boolean hasPending(Long id) {
        if (!Boolean.TRUE.equals(db.queryForObject("select to_regclass('vnpay_attempts') is not null", Boolean.class)))
            return false;
        return Boolean.TRUE.equals(db.queryForObject(
                "select exists(select 1 from vnpay_attempts where booking_id=? and status='PENDING')",
                Boolean.class, id));
    }

    @Transactional
    public String checkout(AccountPrincipal actor, Long id, String ip) {
        var booking = bookings.lockById(id).orElseThrow(ApiException::notFound);
        if (!booking.getCustomerId().equals(actor.id())) throw ApiException.notFound();
        booking.require(BookingStatus.CHECKED_IN);
        if (!enabled()) throw ApiException.badRequest("Chưa cấu hình VNPAY Sandbox.");
        if (payments.existsByBookingIdAndCollectedAtIsNotNull(id)) throw ApiException.conflict("PAID", "Đơn đã thu tiền.");
        sepay.requireNoPending(id);
        var now = clock.instant();
        var pending = db.query("select checkout_url, expires_at from vnpay_attempts where booking_id=? and status='PENDING'",
                (rs, n) -> {
                    if (!rs.getTimestamp(2).toInstant().isAfter(now))
                        throw ApiException.conflict("VNPAY_PENDING", "Link đã hết hạn. Cần đối soát kết quả VNPAY trước khi thu lại.");
                    return rs.getString(1);
                }, id);
        if (!pending.isEmpty()) return pending.get(0);

        String ref = UUID.randomUUID().toString().replace("-", "");
        Instant expires = now.plusSeconds(900);
        var fields = new TreeMap<String,String>();
        fields.put("vnp_Version", "2.1.0");
        fields.put("vnp_Command", "pay");
        fields.put("vnp_TmnCode", terminal);
        fields.put("vnp_TxnRef", ref);
        fields.put("vnp_Amount", booking.getTotalAmount().movePointRight(2).toBigIntegerExact().toString());
        fields.put("vnp_CurrCode", "VND");
        fields.put("vnp_CreateDate", STAMP.format(now));
        fields.put("vnp_ExpireDate", STAMP.format(expires));
        fields.put("vnp_IpAddr", ip);
        fields.put("vnp_Locale", "vn");
        fields.put("vnp_OrderInfo", "Thanh toan san " + id);
        fields.put("vnp_OrderType", "other");
        fields.put("vnp_ReturnUrl", baseUrl.replaceAll("/+$","") + "/bookings/" + id);
        String query = canonical(fields);
        String url = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?" + query + "&vnp_SecureHash=" + sign(query);
        db.update("insert into vnpay_attempts(ref,booking_id,amount,checkout_url,expires_at,status) values(?,?,?,?,?,'PENDING')",
                ref, id, booking.getTotalAmount(), url, java.sql.Timestamp.from(expires));
        return url;
    }

    static String canonical(Map<String,String> fields) {
        return new TreeMap<>(fields).entrySet().stream()
                .filter(e -> !e.getValue().isEmpty())
                .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(),StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }

    private String sign(String data) {
        try {
            var mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA512"));
            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public record Reply(@com.fasterxml.jackson.annotation.JsonProperty("RspCode") String code,
                        @com.fasterxml.jackson.annotation.JsonProperty("Message") String message) {}

    @Transactional
    public Reply notifyPayment(Map<String,String> params) {
        var fields = new TreeMap<>(params);
        String signature = fields.remove("vnp_SecureHash");
        fields.remove("vnp_SecureHashType");
        if (!enabled() || signature == null || !terminal.equals(fields.get("vnp_TmnCode"))
                || !MessageDigest.isEqual(sign(canonical(fields)).getBytes(StandardCharsets.US_ASCII),
                    signature.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII)))
            return new Reply("97","Invalid signature");

        String ref = fields.get("vnp_TxnRef");
        var ids = db.queryForList("select booking_id from vnpay_attempts where ref=?",Long.class,ref);
        if (ids.isEmpty()) return new Reply("01","Order not found");
        var booking = bookings.lockById(ids.get(0)).orElseThrow(ApiException::notFound);
        var attempt = db.queryForMap("select amount,status from vnpay_attempts where ref=?",ref);
        var amount = (BigDecimal)attempt.get("amount");
        if (!amount.movePointRight(2).toBigIntegerExact().toString().equals(fields.get("vnp_Amount"))
                || booking.getTotalAmount().compareTo(amount) != 0) return new Reply("04","Invalid amount");
        if (!"PENDING".equals(attempt.get("status"))) return new Reply("02","Already processed");
        String response = fields.get("vnp_ResponseCode"), status = fields.get("vnp_TransactionStatus");
        if (response == null || status == null) return new Reply("99","Missing result");
        boolean paid = "00".equals(response) && "00".equals(status);
        if (paid) {
            booking.require(BookingStatus.CHECKED_IN);
            payments.save(new Payment(booking,null,clock.instant(),vn.edu.sporthub.constant.enums.PaymentMethod.VNPAY));
        }
        db.update("update vnpay_attempts set status=? where ref=?", paid ? "PAID" : "FAILED",ref);
        return new Reply("00","Confirm success");
    }
}
