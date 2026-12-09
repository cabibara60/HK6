package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.CourtClosure;

import org.springframework.data.jpa.repository.*;

import java.time.Instant;
import java.util.List;

// Repository truy vấn lịch đóng sân.
public interface CourtClosureRepository extends JpaRepository<CourtClosure, Long> {
    // Lấy các khoảng đóng sân trùng với khung thời gian cần kiểm tra.
    @Query(
            "select c from CourtClosure c where c.courtId=:courtId and c.startsAt<:end and"
                    + " c.endsAt>:start order by c.startsAt")
    List<CourtClosure> overlapping(Long courtId, Instant start, Instant end);
}
