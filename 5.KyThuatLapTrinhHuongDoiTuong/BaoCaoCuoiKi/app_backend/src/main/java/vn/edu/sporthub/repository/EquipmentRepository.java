package vn.edu.sporthub.repository;

import vn.edu.sporthub.entity.EquipmentType;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;

import java.util.*;

// Repository truy vấn và khóa bảng equipment_types.
public interface EquipmentRepository extends JpaRepository<EquipmentType, Long> {
    // Lấy danh sách dụng cụ đang cho thuê.
    List<EquipmentType> findByActiveTrueOrderByIdAsc();

    // Khóa ghi bản ghi dụng cụ theo ID.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EquipmentType e where e.id=:id")
    Optional<EquipmentType> lockById(Long id);
}
