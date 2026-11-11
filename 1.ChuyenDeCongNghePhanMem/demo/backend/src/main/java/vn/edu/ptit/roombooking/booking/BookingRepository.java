package vn.edu.ptit.roombooking.booking;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    List<Booking> findByRoomIdAndStartsAtLessThanAndEndsAtGreaterThanOrderByStartsAt(
            UUID roomId, OffsetDateTime endOfDay, OffsetDateTime startOfDay);
}
