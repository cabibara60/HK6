package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.Booking;
import vn.edu.sporthub.constant.enums.BookingStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

import java.time.Instant;
import java.util.*;

// Repository truy vấn và khóa bảng bookings.
public interface BookingRepository extends JpaRepository<Booking, Long> {
    // Tìm đơn theo khách hàng và requestKey.
    Optional<Booking> findByCustomerIdAndRequestKey(Long customerId, UUID requestKey);

    // Khóa ghi bản ghi đơn đặt theo ID.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Booking b where b.id=:id")
    Optional<Booking> lockById(Long id);

    // Projection lấy ID sân của đơn.
    interface LockIds {
        Long getCourtId();
    }

    // Lấy ID sân của đơn trước khi khóa.
    @Query("select b.id as id, b.courtId as courtId from Booking b where b.id=:id")
    Optional<LockIds> lockIds(Long id);

    // Tìm các đơn chưa hủy bị trùng khung giờ trên sân.
    @Query(
            "select b from Booking b where b.courtId=:courtId and"
                + " b.status<>vn.edu.sporthub.constant.enums.BookingStatus.CANCELLED and b.startsAt<:end"
                + " and b.endsAt>:start")
    List<Booking> overlapping(Long courtId, Instant start, Instant end);

    // Kiểm tra sân có đơn đang ở trạng thái chỉ định hay không.
    boolean existsByCourtIdAndStatus(Long courtId, BookingStatus status);

    // Kiểm tra sân còn đơn đang dùng hoặc chưa hết giờ hay không.
    @Query(
            "select count(b)>0 from Booking b where b.courtId=:id and"
                + " (b.status=vn.edu.sporthub.constant.enums.BookingStatus.CHECKED_IN or"
                + " (b.status<>vn.edu.sporthub.constant.enums.BookingStatus.CANCELLED and b.endsAt>:now))")
    boolean hasActiveUse(Long id, Instant now);

    // Lấy danh sách đơn của khách hàng có phân trang.
    @Query("select b from Booking b where b.customerId=:customerId and "
            + "((:rental=true and b.courtId is null) or (:rental=false and b.courtId is not null)) "
            + "order by b.createdAt desc,b.id desc")
    Page<Booking> customerPage(Long customerId, boolean rental, Pageable page);

    // Lấy danh sách đơn theo ngày và trạng thái cho admin.
    @Query(
            "select b from Booking b where b.startsAt>=:start and b.startsAt<:end and (:status is"
                            + " null or b.status=:status) and "
                            + "((:rental=true and b.courtId is null) or (:rental=false and b.courtId is not null)) "
                            + "order by b.startsAt,b.id")
    Page<Booking> adminPage(Instant start, Instant end, BookingStatus status, boolean rental, Pageable page);

    // Projection đếm số đơn theo trạng thái.
    interface StatusCount {
        String getStatus();

        long getCount();
    }

    // Đếm số lượng đơn theo từng trạng thái trong khoảng thời gian.
    @Query(
            value =
                    "select status, count(*) as count from bookings where starts_at>=:start and"
                            + " starts_at<:end group by status",
            nativeQuery = true)
    List<StatusCount> statusCounts(Instant start, Instant end);
}
