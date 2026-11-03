package vn.edu.sporthub.court;

import org.springframework.data.jpa.repository.*;

import java.time.Instant;
import java.util.List;

public interface CourtClosureRepository extends JpaRepository<CourtClosure, Long> {
    @Query(
            "select c from CourtClosure c where c.courtId=:courtId and c.startsAt<:end and"
                    + " c.endsAt>:start order by c.startsAt")
    List<CourtClosure> overlapping(Long courtId, Instant start, Instant end);
}
