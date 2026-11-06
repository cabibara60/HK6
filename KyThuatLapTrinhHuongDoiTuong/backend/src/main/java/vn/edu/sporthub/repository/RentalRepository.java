package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.RentalAllocation;

import org.springframework.data.jpa.repository.*;

import java.time.Instant;
import java.util.List;

public interface RentalRepository extends JpaRepository<RentalAllocation, Long> {
    @Query(
            "select r.equipmentTypeId from RentalAllocation r where r.booking.id=:bookingId order"
                    + " by r.equipmentTypeId")
    List<Long> equipmentIds(Long bookingId);

    interface Usage {
        Long getEquipmentTypeId();

        long getQuantity();
    }

    interface Reservation {
        Long getEquipmentTypeId();

        int getQuantity();

        Instant getStartsAt();

        Instant getEndsAt();
    }

    @Query(
            value =
                    """
                    select r.equipment_type_id as equipmentTypeId, sum(r.quantity) as quantity
                    from rental_allocations r join bookings b on b.id=r.booking_id
                    where b.status<>'CANCELLED' and b.starts_at<:end and b.ends_at>:start
                    group by r.equipment_type_id
                    """,
            nativeQuery = true)
    List<Usage> reserved(Instant start, Instant end);

    @Query(
            value =
                    """
                    select equipment_type_id as equipmentTypeId, sum(handed_over_quantity-returned_quantity) as quantity
                    from rental_allocations group by equipment_type_id
                    """,
            nativeQuery = true)
    List<Usage> outstanding();

    @Query(
            value =
                    """
                    select r.equipment_type_id as equipmentTypeId, r.quantity, b.starts_at as startsAt, b.ends_at as endsAt
                    from rental_allocations r join bookings b on b.id=r.booking_id
                    where b.status<>'CANCELLED' and b.starts_at<:end and b.ends_at>:start
                    """,
            nativeQuery = true)
    List<Reservation> reservations(Instant start, Instant end);

    @Query(
            value =
                    """
                    select exists(select 1 from rental_allocations r join bookings b on b.id=r.booking_id
                    where r.equipment_type_id=:id and ((b.status<>'CANCELLED' and b.ends_at>:now)
                    or r.handed_over_quantity>r.returned_quantity))
                    """,
            nativeQuery = true)
    boolean hasActiveUse(Long id, Instant now);
}
