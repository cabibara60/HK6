package vn.edu.sporthub.service;

import vn.edu.sporthub.dto.BookingView;
import vn.edu.sporthub.dto.PageResponse;
import vn.edu.sporthub.entity.Booking;
import vn.edu.sporthub.constant.enums.BookingStatus;
import vn.edu.sporthub.exception.ApiException;
import vn.edu.sporthub.repository.BookingRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.edu.sporthub.security.AccountPrincipal;
import vn.edu.sporthub.repository.PaymentRepository;

import java.time.*;
import java.util.*;

// Service chỉ đọc phục vụ xem chi tiết và phân trang danh sách đơn.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingQueryService {
    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final Clock clock;

    // Lấy chi tiết đơn và trạng thái thanh toán theo ID.
    public BookingView detail(AccountPrincipal actor, Long id) {
        var b = bookings.findById(id).orElseThrow(ApiException::notFound);
        BookingService.authorize(actor, b);
        var payment = payments.findByBookingId(id);
        boolean paid = payment.filter(p -> p.getCollectedAt() != null).isPresent();
        boolean pending = payment.filter(p -> p.getCollectedAt() == null).isPresent();
        return BookingView.from(b, paid, pending, actor, clock.instant());
    }

    // Lấy danh sách đơn đặt sân phân trang.
    public PageResponse<BookingView.Summary> list(
            AccountPrincipal actor, LocalDate date, BookingStatus status, int page, int size) {
        return list(actor, date, status, page, size, false);
    }

    // Lấy danh sách đơn đặt sân hoặc thuê dụng cụ có phân trang cho admin/khách.
    public PageResponse<BookingView.Summary> list(
            AccountPrincipal actor, LocalDate date, BookingStatus status, int page, int size, boolean rental) {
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
                            rental,
                            request);
        } else result = bookings.customerPage(actor.id(), rental, request);
        // Một query cho payment của cả trang; không chạy existsPayment trên từng dòng.
        var ids = result.stream().map(Booking::getId).toList();
        var paid = ids.isEmpty() ? Set.<Long>of() : new HashSet<>(payments.paidBookingIds(ids));
        return PageResponse.from(
                result.map(b -> BookingView.Summary.from(b, paid.contains(b.getId()))));
    }
}
