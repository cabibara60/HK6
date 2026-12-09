package vn.edu.sporthub.service;

import vn.edu.sporthub.entity.Court;
import vn.edu.sporthub.entity.Booking;
import vn.edu.sporthub.entity.CourtClosure;
import vn.edu.sporthub.repository.BookingRepository;
import vn.edu.sporthub.repository.CourtClosureRepository;
import vn.edu.sporthub.repository.CourtRepository;
import vn.edu.sporthub.repository.RentalRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.edu.sporthub.exception.ApiException;
import vn.edu.sporthub.repository.EquipmentRepository;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

// Service tính lịch khung giờ trống và số lượng dụng cụ khả dụng theo ngày.
@Service
@RequiredArgsConstructor
public class AvailabilityService {
    private final CourtRepository courts;
    private final CourtClosureRepository closures;
    private final BookingRepository bookings;
    private final EquipmentRepository equipment;
    private final RentalRepository rentals;
    private final Clock clock;

    // DTO số lượng dụng cụ còn lại trong một khung giờ.
    public record Stock(Long equipmentTypeId, String name, int available, BigDecimal rentalPrice) {}

    // DTO thông tin trạng thái trống/bận của một khung giờ.
    public record Slot(
            Instant startsAt,
            Instant endsAt,
            boolean available,
            String reason,
            List<Stock> equipment) {}

    // Lấy danh sách 16 khung giờ (06:00-22:00) và dụng cụ khả dụng trong ngày.
    @Transactional(readOnly = true)
    public List<Slot> slots(Long courtId, LocalDate date) {
        if (courtId != null)
            courts.findById(courtId).filter(Court::isActive).orElseThrow(ApiException::notFound);
        var today = LocalDate.now(clock.withZone(BookingPolicy.ZONE));
        if (date.isBefore(today) || date.isAfter(today.plusDays(30)))
            throw ApiException.badRequest("Ngày ngoài phạm vi đặt sân.");
        var start = BookingPolicy.dayStart(date);
        var end = BookingPolicy.dayStart(date.plusDays(1));
        // Query theo cả ngày; 16 slot phía dưới chỉ xử lý trong bộ nhớ, không N+1.
        var reserved = courtId == null ? List.<Booking>of() : bookings.overlapping(courtId, start, end);
        var closed = courtId == null ? List.<CourtClosure>of() : closures.overlapping(courtId, start, end);
        var stock = equipment.findByActiveTrueOrderByIdAsc();
        var allocations = rentals.reservations(start, end);
        var result = new ArrayList<Slot>();
        for (int hour = 6; hour < 22; hour++) {
            var s = date.atTime(hour, 0).atZone(BookingPolicy.ZONE).toInstant();
            var e = s.plusSeconds(3600);
            String reason =
                    !s.isAfter(clock.instant())
                            ? "Đã qua giờ"
                            : closed.stream()
                                            .anyMatch(
                                                    c ->
                                                            c.getStartsAt().isBefore(e)
                                                                    && c.getEndsAt().isAfter(s))
                                    ? "Đóng sân"
                                    : reserved.stream()
                                                    .anyMatch(
                                                            b ->
                                                                    b.getStartsAt().isBefore(e)
                                                                            && b.getEndsAt()
                                                                                    .isAfter(s))
                                            ? "Đã được đặt"
                                            : null;
            var quantities = new HashMap<Long, Long>();
            allocations.stream()
                    .filter(r -> r.getStartsAt().isBefore(e) && r.getEndsAt().isAfter(s))
                    .forEach(
                            r ->
                                    quantities.merge(
                                            r.getEquipmentTypeId(),
                                            (long) r.getQuantity(),
                                            Long::sum));
            var available =
                    stock.stream()
                            .map(
                                    t ->
                                            new Stock(
                                                    t.getId(),
                                                    t.getName(),
                                                    (int)
                                                            Math.max(
                                                                    0,
                                                                    t.getTotalQuantity()
                                                                            - quantities
                                                                                    .getOrDefault(
                                                                                            t
                                                                                                    .getId(),
                                                                                            0L)),
                                                    t.getRentalPrice()))
                            .toList();
            result.add(new Slot(s, e, reason == null, reason, available));
        }
        return result;
    }
}
