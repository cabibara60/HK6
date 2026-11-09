package vn.edu.sporthub.service;

import vn.edu.sporthub.dto.CatalogInput;
import vn.edu.sporthub.entity.Court;
import vn.edu.sporthub.entity.CourtClosure;
import vn.edu.sporthub.entity.EquipmentType;
import vn.edu.sporthub.repository.BookingRepository;
import vn.edu.sporthub.repository.CourtClosureRepository;
import vn.edu.sporthub.repository.CourtRepository;
import vn.edu.sporthub.repository.EquipmentRepository;
import vn.edu.sporthub.repository.RentalRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.edu.sporthub.exception.ApiException;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CatalogService {
    private final CourtRepository courts;
    private final CourtClosureRepository closures;
    private final EquipmentRepository equipment;
    private final BookingRepository bookings;
    private final RentalRepository rentals;
    private final Clock clock;

    public record CourtView(
            Long id, String name, String imageUrl, BigDecimal hourlyPrice, boolean active) {
        static CourtView from(Court c) {
            return new CourtView(
                    c.getId(), c.getName(), c.getImageUrl(), c.getHourlyPrice(), c.isActive());
        }
    }

    public record EquipmentView(
            Long id, String name, int totalQuantity, BigDecimal rentalPrice, boolean active) {
        static EquipmentView from(EquipmentType e) {
            return new EquipmentView(
                    e.getId(), e.getName(), e.getTotalQuantity(), e.getRentalPrice(), e.isActive());
        }
    }

    public record ClosureView(
            Long id, Long courtId, Instant startsAt, Instant endsAt, String reason) {
        static ClosureView from(CourtClosure c) {
            return new ClosureView(
                    c.getId(), c.getCourtId(), c.getStartsAt(), c.getEndsAt(), c.getReason());
        }
    }

    @Transactional(readOnly = true)
    public List<CourtView> courts(boolean admin) {
        return (admin ? courts.findAll(Sort.by("id")) : courts.findByActiveTrueOrderByIdAsc())
                .stream().map(CourtView::from).toList();
    }

    @Transactional(readOnly = true)
    public CourtView court(Long id) {
        var c = courts.findById(id).filter(Court::isActive).orElseThrow(ApiException::notFound);
        return CourtView.from(c);
    }

    @Transactional(readOnly = true)
    public List<EquipmentView> equipment(boolean admin) {
        return (admin ? equipment.findAll(Sort.by("id")) : equipment.findByActiveTrueOrderByIdAsc())
                .stream().map(EquipmentView::from).toList();
    }

    @Transactional(timeout = 15)
    public CourtView saveCourt(Long id, CatalogInput.CourtInput r) {
        var c =
                id == null
                        ? new Court(r.name(), r.imageUrl(), r.hourlyPrice(), clock.instant())
                        : courts.lockById(id).orElseThrow(ApiException::notFound);
        if (id != null && !r.active() && bookings.hasActiveUse(id, clock.instant()))
            throw ApiException.conflict(
                    "COURT_IN_USE", "Sân còn đơn sử dụng hoặc phân bổ chưa hết giờ.");
        c.update(r.name(), r.imageUrl(), r.hourlyPrice(), r.active());
        return CourtView.from(courts.save(c));
    }

    @Transactional(timeout = 15)
    public EquipmentView saveEquipment(Long id, CatalogInput.EquipmentInput r) {
        var e =
                id == null
                        ? new EquipmentType(r.name(), r.totalQuantity(), r.rentalPrice())
                        : equipment.lockById(id).orElseThrow(ApiException::notFound);
        if (id != null
                && (!r.active() || r.totalQuantity() < e.getTotalQuantity())
                && rentals.hasActiveUse(id, clock.instant()))
            throw ApiException.conflict(
                    "EQUIPMENT_IN_USE", "Dụng cụ còn phân bổ hoặc chưa được trả.");
        e.update(r.name(), r.totalQuantity(), r.rentalPrice(), r.active());
        return EquipmentView.from(equipment.save(e));
    }

    @Transactional(readOnly = true)
    public List<ClosureView> closures(Long courtId, LocalDate date) {
        return closures
                .overlapping(
                        courtId,
                        BookingPolicy.dayStart(date),
                        BookingPolicy.dayStart(date.plusDays(1)))
                .stream()
                .map(ClosureView::from)
                .toList();
    }

    @Transactional(timeout = 15)
    public ClosureView close(Long admin, CatalogInput.ClosureInput input) {
        courts.lockById(input.courtId()).orElseThrow(ApiException::notFound);
        var start = input.startsAt().toInstant();
        var end = input.endsAt().toInstant();
        if (!start.isBefore(end))
            throw ApiException.badRequest("Giờ kết thúc phải sau giờ bắt đầu.");
        if (!bookings.overlapping(input.courtId(), start, end).isEmpty())
            throw ApiException.conflict("BOOKING_EXISTS", "Khoảng đóng sân đang có đơn đặt.");
        return ClosureView.from(
                closures.save(
                        new CourtClosure(
                                input.courtId(),
                                start,
                                end,
                                input.reason(),
                                admin,
                                clock.instant())));
    }

    @Transactional(timeout = 15)
    public void open(Long id) {
        var closure = closures.findById(id).orElseThrow(ApiException::notFound);
        courts.lockById(closure.getCourtId()).orElseThrow(ApiException::notFound);
        closures.delete(closure);
    }
}
