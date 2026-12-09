package vn.edu.sporthub.service;

import vn.edu.sporthub.constant.enums.BookingStatus;
import vn.edu.sporthub.entity.Payment;
import vn.edu.sporthub.repository.BookingRepository;
import vn.edu.sporthub.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import vn.edu.sporthub.exception.ApiException;
import vn.edu.sporthub.constant.enums.PaymentMethod;
import vn.edu.sporthub.security.AccountPrincipal;

import java.math.BigDecimal;
import java.time.*;

// Service xác nhận thu tiền mặt và xác nhận SePay tại quầy.
@Service
@RequiredArgsConstructor
public class PaymentService {
    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final Clock clock;
    private final SepayService sepay;

    public record Receipt(
            Long id, Long bookingId, BigDecimal amount, String method, Instant collectedAt) {
        static Receipt from(Payment p) {
            return new Receipt(
                    p.getId(), p.getBookingId(), p.getAmount(), p.getMethod().name(), p.getCollectedAt());
        }
    }

    // Ghi nhận thu tiền mặt CASH cho đơn đã check-in.
    @Transactional(timeout = 15)
    public Receipt collect(Long admin, Long id) {
        var b = bookings.lockById(id).orElseThrow(ApiException::notFound);
        sepay.requireNoPending(id);
        var previous = payments.findByBookingId(id);
        if (previous.isPresent()) {
            var p = previous.get();
            if (p.getMethod() != PaymentMethod.CASH || p.getAmount().compareTo(b.getTotalAmount()) != 0)
                throw ApiException.conflict("PAYMENT_CONFLICT", "Bản ghi thu tiền không khớp.");
            return Receipt.from(p);
        }
        b.require(BookingStatus.CHECKED_IN);
        return Receipt.from(payments.save(new Payment(b, admin, clock.instant())));
    }

    // Xác nhận thủ công đã nhận tiền chuyển khoản SePay cho đơn.
    @Transactional(timeout = 15)
    public Receipt confirmSepay(AccountPrincipal actor, Long id) {
        if (!actor.admin())
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Chỉ admin được xác nhận nhận tiền.");
        var booking = bookings.lockById(id).orElseThrow(ApiException::notFound);
        var payment = payments.findByBookingId(id)
                .orElseThrow(() -> ApiException.conflict("NO_SEPAY_PAYMENT", "Đơn chưa có hóa đơn SePay."));
        if (payment.getMethod() != PaymentMethod.SEPAY || payment.getInvoice() == null
                || payment.getAmount().compareTo(booking.getTotalAmount()) != 0)
            throw ApiException.conflict("PAYMENT_CONFLICT", "Thông tin thanh toán SePay không khớp với đơn.");
        if (payment.getCollectedAt() != null) return Receipt.from(payment);
        if (booking.getStatus() != BookingStatus.CONFIRMED && booking.getStatus() != BookingStatus.CHECKED_IN)
            throw ApiException.conflict("INVALID_STATE", "Trạng thái đơn không cho phép xác nhận nhận tiền.");
        payment.confirmSepayManually(actor.id(), clock.instant());
        return Receipt.from(payment);
    }
}
