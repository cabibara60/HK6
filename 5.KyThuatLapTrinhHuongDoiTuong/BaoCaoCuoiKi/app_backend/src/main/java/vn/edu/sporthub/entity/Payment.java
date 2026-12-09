package vn.edu.sporthub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import lombok.*;
import vn.edu.sporthub.constant.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;

// Thực thể biên nhận thanh toán của đơn đặt.
@Entity
@Table(name = "payment_records")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long bookingId;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal amount;

    @Column(nullable = false, length = 10)
    @Enumerated(value = EnumType.STRING)
    private PaymentMethod method;

    private Long collectedBy;

    private Instant collectedAt;

    @Column(length = 32, unique = true)
    private String invoice;

    @Column(length = 128, unique = true)
    private String transactionId;

    // Tạo bản ghi SePay ở trạng thái chờ thanh toán.
    public static Payment pendingSepay(Booking booking) {
        return new Payment(booking, null, null, PaymentMethod.SEPAY);
    }

    // Sinh mã hóa đơn SePay theo ID bản ghi.
    public void assignSepayInvoice() {
        if (id == null || id > 99_999_999L)
            throw new IllegalStateException("Không thể tạo mã thanh toán SePay.");
        invoice = "sport" + String.format(java.util.Locale.ROOT, "%08d", id);
    }

    // Cập nhật trạng thái đã nhận tiền từ webhook SePay.
    public void confirmSepay(String transactionId, Instant now) {
        this.transactionId = transactionId;
        this.collectedAt = now;
    }

    // Đánh dấu admin đã xác nhận nhận tiền SePay tại quầy.
    public void confirmSepayManually(Long collector, Instant now) {
        this.collectedBy = collector;
        this.collectedAt = now;
    }

    // Tạo biên nhận thu tiền mặt CASH.
    public Payment(Booking booking, Long collector, Instant at) {
        this(booking, collector, at, PaymentMethod.CASH);
    }

    // Tạo biên nhận thanh toán theo phương thức chỉ định.
    public Payment(Booking booking, Long collector, Instant at, PaymentMethod method) {
        this.bookingId = booking.getId();
        this.amount = booking.getTotalAmount();
        this.collectedBy = collector;
        this.collectedAt = at;
        this.method = method;
    }

    @AssertTrue(message = "Invalid PaymentRecord business values")
    private boolean isBusinessValid() {
        return amount != null && amount.signum() > 0 && method != null;
    }
}
