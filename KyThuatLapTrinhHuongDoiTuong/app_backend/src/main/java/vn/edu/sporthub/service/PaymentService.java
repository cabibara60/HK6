package vn.edu.sporthub.service;

import vn.edu.sporthub.entity.BookingStatus;
import vn.edu.sporthub.entity.Payment;
import vn.edu.sporthub.repository.BookingRepository;
import vn.edu.sporthub.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.edu.sporthub.exception.ApiException;

import java.math.BigDecimal;
import java.time.*;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final Clock clock;
    private final VnpayService vnpay;
    private final SepayService sepay;

    public record Receipt(
            Long id, Long bookingId, BigDecimal amount, String method, Instant collectedAt) {
        static Receipt from(Payment p) {
            return new Receipt(
                    p.getId(), p.getBookingId(), p.getAmount(), p.getMethod().name(), p.getCollectedAt());
        }
    }

    @Transactional(timeout = 15)
    public Receipt collect(Long admin, Long id) {
        var b = bookings.lockById(id).orElseThrow(ApiException::notFound);
        sepay.requireNoPending(id);
        var previous = payments.findByBookingId(id);
        if (previous.isPresent()) {
            var p = previous.get();
            if (p.getMethod() != vn.edu.sporthub.constant.enums.PaymentMethod.CASH || p.getAmount().compareTo(b.getTotalAmount()) != 0)
                throw ApiException.conflict("PAYMENT_CONFLICT", "Bản ghi thu tiền không khớp.");
            return Receipt.from(p);
        }
        b.require(BookingStatus.CHECKED_IN);
        if (vnpay.hasPending(id)) throw ApiException.conflict("VNPAY_PENDING", "Đơn đang chờ kết quả VNPAY.");
        return Receipt.from(payments.save(new Payment(b, admin, clock.instant())));
    }
}
