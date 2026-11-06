package vn.edu.sporthub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;

import lombok.*;

import vn.edu.sporthub.entity.Booking;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment_records")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long bookingId;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal amount;

    @Column(nullable = false, length = 10)
    private String method;

    @Column(nullable = false)
    private Long collectedBy;

    @Column(nullable = false)
    private Instant collectedAt;

    public PaymentRecord(Booking booking, Long admin, Instant now) {
        bookingId = booking.getId();
        amount = booking.getTotalAmount();
        method = "CASH";
        collectedBy = admin;
        collectedAt = now;
    }
    @AssertTrue(message = "Invalid PaymentRecord business values")
    private boolean isBusinessValid() {
        return amount != null && amount.signum() > 0 && "CASH".equals(method);
    }
}
