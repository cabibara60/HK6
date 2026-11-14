package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.Booking;
import vn.edu.sporthub.constant.enums.BookingStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

import java.time.Instant;
import java.util.*;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByCustomerIdAndRequestKey(Long customerId, UUID requestKey);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id=:id")
    Optional<Booking> lockById(Long id);

    interface LockIds {
        Long getCourtId();
    }

    @Query("select b.id as id, b.courtId as courtId from Booking b where b.id=:id")
    Optional<LockIds> lockIds(Long id);

    @Query(
            "select b from Booking b where b.courtId=:courtId and"
                + " b.status<>vn.edu.sporthub.entity.BookingStatus.CANCELLED and b.startsAt<:end"
                + " and b.endsAt>:start")
    List<Booking> overlapping(Long courtId, Instant start, Instant end);

    boolean existsByCourtIdAndStatus(Long courtId, BookingStatus status);

    @Query(
            "select count(b)>0 from Booking b where b.courtId=:id and"
                + " (b.status=vn.edu.sporthub.entity.BookingStatus.CHECKED_IN or"
                + " (b.status<>vn.edu.sporthub.entity.BookingStatus.CANCELLED and b.endsAt>:now))")
    boolean hasActiveUse(Long id, Instant now);

    @Query("select b from Booking b where b.customerId=:customerId and "
            + "((:rental=true and b.courtId is null) or (:rental=false and b.courtId is not null)) "
            + "order by b.createdAt desc,b.id desc")
    Page<Booking> customerPage(Long customerId, boolean rental, Pageable page);

    @Query(
            "select b from Booking b where b.startsAt>=:start and b.startsAt<:end and (:status is"
                            + " null or b.status=:status) and "
                            + "((:rental=true and b.courtId is null) or (:rental=false and b.courtId is not null)) "
                            + "order by b.startsAt,b.id")
    Page<Booking> adminPage(Instant start, Instant end, BookingStatus status, boolean rental, Pageable page);

    interface StatusCount {
        String getStatus();

        long getCount();
    }

    @Query(
            value =
                    "select status, count(*) as count from bookings where starts_at>=:start and"
                            + " starts_at<:end group by status",
            nativeQuery = true)
    List<StatusCount> statusCounts(Instant start, Instant end);
}
