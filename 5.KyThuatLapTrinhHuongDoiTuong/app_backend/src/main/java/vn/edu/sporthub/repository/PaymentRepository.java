package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.Payment;

import org.springframework.data.jpa.repository.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

// Repository truy vấn bảng payment_records.
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    // Tìm bản ghi thanh toán theo ID đơn đặt.
    Optional<Payment> findByBookingId(Long bookingId);

    // Tìm bản ghi thanh toán theo mã hóa đơn SePay.
    Optional<Payment> findByInvoiceIgnoreCase(String invoice);

    // Lấy ID đơn đặt theo mã hóa đơn SePay.
    @Query("select p.bookingId from Payment p where lower(p.invoice) = lower(:invoice)")
    Optional<Long> bookingIdForInvoice(String invoice);

    // Kiểm tra đơn đã thu tiền hay chưa.
    boolean existsByBookingIdAndCollectedAtIsNotNull(Long bookingId);

    // Lấy danh sách ID các đơn đã thanh toán trong trang hiện tại.
    @Query("select p.bookingId from Payment p where p.bookingId in :ids and p.collectedAt is not null")
    List<Long> paidBookingIds(Collection<Long> ids);

    // Tính tổng tiền đã thu trong khoảng thời gian.
    @Query(
            "select coalesce(sum(p.amount),0) from Payment p where p.collectedAt>=:start and"
                    + " p.collectedAt<:end")
    BigDecimal collected(Instant start, Instant end);
}
