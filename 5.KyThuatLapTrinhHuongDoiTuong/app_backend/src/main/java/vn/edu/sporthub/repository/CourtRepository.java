package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.Court;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;

import java.util.*;

// Repository truy vấn và khóa bảng courts.
public interface CourtRepository extends JpaRepository<Court, Long> {
    // Lấy danh sách sân đang mở hoạt động.
    List<Court> findByActiveTrueOrderByIdAsc();

    // Khóa ghi bản ghi sân theo ID.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Court c where c.id=:id")
    Optional<Court> lockById(Long id);
}
