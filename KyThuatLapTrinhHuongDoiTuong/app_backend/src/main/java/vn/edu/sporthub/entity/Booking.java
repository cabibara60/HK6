package vn.edu.sporthub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;

import lombok.*;

import vn.edu.sporthub.exception.ApiException;
import vn.edu.sporthub.entity.Court;
import vn.edu.sporthub.entity.EquipmentType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "bookings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String bookingCode;

    @Column(nullable = false)
    private Long customerId;

    private Long courtId;

    @Column(nullable = false, length = 100)
    private String courtNameSnapshot;

    @Column(nullable = false)
    private Instant startsAt;

    @Column(nullable = false)
    private Instant endsAt;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal courtPriceSnapshot;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal rentalSubtotal;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    @Column(length = 500)
    private String cancelledReason;

    @Column(nullable = false)
    private UUID requestKey;

    @Column(nullable = false, length = 64)
    private String requestFingerprint;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant checkedInAt;
    private Instant completedAt;
    private Instant cancelledAt;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    private List<RentalAllocation> rentals = new ArrayList<>();

    // Static factory: tạo đơn và chụp giá tại thời điểm đặt.
    public static Booking confirm(
            Long customer,
            Court court,
            Instant start,
            UUID key,
            String fingerprint,
            Map<EquipmentType, Integer> equipment,
            Instant now) {
        var b = new Booking();
        b.bookingCode =
                "SH-" + UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT);
        b.customerId = customer;
        b.courtId = court == null ? null : court.getId();
        b.courtNameSnapshot = court == null ? "Thuê dụng cụ" : court.getName();
        b.startsAt = start;
        b.endsAt = start.plusSeconds(3600);
        b.courtPriceSnapshot = court == null ? BigDecimal.ZERO : court.getHourlyPrice();
        b.requestKey = key;
        b.requestFingerprint = fingerprint;
        b.createdAt = now;
        b.status = BookingStatus.CONFIRMED;
        equipment.forEach(
                (type, quantity) -> b.rentals.add(new RentalAllocation(b, type, quantity)));
        b.rentalSubtotal =
                b.rentals.stream()
                        .map(RentalAllocation::getLineTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        b.totalAmount = b.courtPriceSnapshot.add(b.rentalSubtotal);
        if (b.totalAmount.compareTo(new BigDecimal("99999999999999")) > 0)
            throw ApiException.badRequest("Tổng tiền vượt giới hạn.");
        return b;
    }

    public List<RentalAllocation> getRentals() {
        return Collections.unmodifiableList(rentals);
    }

    public void require(BookingStatus expected) {
        if (status != expected)
            throw ApiException.conflict(
                    "INVALID_STATE", "Trạng thái đơn không cho phép thao tác này.");
    }

    public void cancel(String reason, Instant now) {
        require(BookingStatus.CONFIRMED);
        status = BookingStatus.CANCELLED;
        cancelledReason = reason;
        cancelledAt = now;
    }

    public void checkIn(Instant now) {
        require(BookingStatus.CONFIRMED);
        rentals.forEach(RentalAllocation::handOver);
        status = BookingStatus.CHECKED_IN;
        checkedInAt = now;
    }

    public void returnEquipment() {
        require(BookingStatus.CHECKED_IN);
        rentals.forEach(RentalAllocation::returnAll);
    }

    public boolean allReturned() {
        return rentals.stream().allMatch(RentalAllocation::isReturned);
    }

    public void complete(boolean paid, Instant now) {
        require(BookingStatus.CHECKED_IN);
        if (!paid || !allReturned())
            throw ApiException.conflict("NOT_READY", "Cần thu tiền và nhận trả đủ dụng cụ.");
        status = BookingStatus.COMPLETED;
        completedAt = now;
    }
    @AssertTrue(message = "Invalid Booking business values")
    private boolean isBusinessValid() {
        return startsAt != null && endsAt != null && endsAt.equals(startsAt.plusSeconds(3600))
                && courtPriceSnapshot != null
                && (courtId == null ? courtPriceSnapshot.signum() == 0 && !rentals.isEmpty()
                                    : courtPriceSnapshot.signum() > 0)
                && rentalSubtotal != null && rentalSubtotal.signum() >= 0
                && totalAmount != null && totalAmount.compareTo(courtPriceSnapshot.add(rentalSubtotal)) == 0
                && status != null;
    }
}
