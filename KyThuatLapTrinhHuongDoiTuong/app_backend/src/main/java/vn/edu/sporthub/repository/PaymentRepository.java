package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.Payment;

import org.springframework.data.jpa.repository.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByBookingId(Long bookingId);

    Optional<Payment> findByInvoiceIgnoreCase(String invoice);

    @Query("select p.bookingId from Payment p where lower(p.invoice) = lower(:invoice)")
    Optional<Long> bookingIdForInvoice(String invoice);

    boolean existsByBookingIdAndCollectedAtIsNotNull(Long bookingId);

    @Query("select p.bookingId from Payment p where p.bookingId in :ids and p.collectedAt is not null")
    List<Long> paidBookingIds(Collection<Long> ids);

    @Query(
            "select coalesce(sum(p.amount),0) from Payment p where p.collectedAt>=:start and"
                    + " p.collectedAt<:end")
    BigDecimal collected(Instant start, Instant end);
}
