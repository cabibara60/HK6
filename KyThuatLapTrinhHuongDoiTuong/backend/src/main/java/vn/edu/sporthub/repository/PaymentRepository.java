package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.PaymentRecord;

import org.springframework.data.jpa.repository.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public interface PaymentRepository extends JpaRepository<PaymentRecord, Long> {
    Optional<PaymentRecord> findByBookingId(Long bookingId);

    boolean existsByBookingId(Long bookingId);

    @Query("select p.bookingId from PaymentRecord p where p.bookingId in :ids")
    List<Long> paidBookingIds(Collection<Long> ids);

    @Query(
            "select coalesce(sum(p.amount),0) from PaymentRecord p where p.collectedAt>=:start and"
                    + " p.collectedAt<:end")
    BigDecimal collected(Instant start, Instant end);
}
