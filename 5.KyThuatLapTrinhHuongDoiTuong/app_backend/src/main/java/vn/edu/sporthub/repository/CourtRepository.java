package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.Court;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface CourtRepository extends JpaRepository<Court, Long> {
    List<Court> findByActiveTrueOrderByIdAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Court c where c.id=:id")
    Optional<Court> lockById(Long id);
}
