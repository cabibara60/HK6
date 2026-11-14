package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.EquipmentType;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface EquipmentRepository extends JpaRepository<EquipmentType, Long> {
    List<EquipmentType> findByActiveTrueOrderByIdAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EquipmentType e where e.id=:id")
    Optional<EquipmentType> lockById(Long id);
}
