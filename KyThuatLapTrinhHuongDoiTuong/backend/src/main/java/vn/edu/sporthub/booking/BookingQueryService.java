package vn.edu.sporthub.booking;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.edu.sporthub.auth.AccountPrincipal;
import vn.edu.sporthub.common.*;
import vn.edu.sporthub.payment.PaymentRepository;

import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingQueryService {
    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final Clock clock;

    public BookingView detail(AccountPrincipal actor, Long id) {
        var b = bookings.findById(id).orElseThrow(ApiException::notFound);
        BookingService.authorize(actor, b);
        return BookingView.from(b, payments.existsByBookingId(id), actor, clock.instant());
    }

    public PageResponse<BookingView.Summary> list(
            AccountPrincipal actor, LocalDate date, BookingStatus status, int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw ApiException.badRequest("Phân trang không hợp lệ.");
        var request = PageRequest.of(page, size);
        Page<Booking> result;
        if (actor.admin()) {
            if (date == null) date = LocalDate.now(clock.withZone(BookingPolicy.ZONE));
            result =
                    bookings.adminPage(
                            BookingPolicy.dayStart(date),
                            BookingPolicy.dayStart(date.plusDays(1)),
                            status,
                            request);
        } else result = bookings.findByCustomerIdOrderByCreatedAtDescIdDesc(actor.id(), request);
        // Một query cho payment của cả trang; không chạy existsPayment trên từng dòng.
        var ids = result.stream().map(Booking::getId).toList();
        var paid = ids.isEmpty() ? Set.<Long>of() : new HashSet<>(payments.paidBookingIds(ids));
        return PageResponse.from(
                result.map(b -> BookingView.Summary.from(b, paid.contains(b.getId()))));
    }
}
