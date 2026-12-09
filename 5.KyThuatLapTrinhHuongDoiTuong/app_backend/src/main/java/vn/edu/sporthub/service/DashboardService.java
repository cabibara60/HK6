package vn.edu.sporthub.service;

import org.springframework.stereotype.Service;

import vn.edu.sporthub.constant.enums.BookingStatus;
import vn.edu.sporthub.repository.BookingRepository;
import vn.edu.sporthub.repository.RentalRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.transaction.annotation.Transactional;
import vn.edu.sporthub.repository.PaymentRepository;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

// Service thống kê số liệu cho màn hình quản trị Dashboard.
@Service
@RequiredArgsConstructor
public class DashboardService {
    private final BookingRepository bookings;
    private final RentalRepository rentals;
    private final PaymentRepository payments;
    private final Clock clock;

    // DTO tổng hợp số đơn, tiền thực thu và dụng cụ chưa trả.
    public record Summary(
            LocalDate date,
            Map<String, Long> bookingsByStatus,
            BigDecimal collectedAmount,
            long outstandingEquipment) {}

    // Tính số liệu thống kê của ngày chỉ định (mặc định hôm nay).
    @Transactional(readOnly = true)
    public Summary summary(LocalDate date) {
        if (date == null) date = LocalDate.now(clock.withZone(BookingPolicy.ZONE));
        var start = BookingPolicy.dayStart(date);
        var end = BookingPolicy.dayStart(date.plusDays(1));
        var counts = new LinkedHashMap<String, Long>();
        for (var status : BookingStatus.values()) counts.put(status.name(), 0L);
        bookings.statusCounts(start, end).forEach(s -> counts.put(s.getStatus(), s.getCount()));
        return new Summary(
                date,
                counts,
                payments.collected(start, end),
                rentals.outstanding().stream()
                        .mapToLong(RentalRepository.Usage::getQuantity)
                        .sum());
    }
}
