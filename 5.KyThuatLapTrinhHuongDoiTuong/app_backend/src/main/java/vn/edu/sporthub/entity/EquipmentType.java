package vn.edu.sporthub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;

import lombok.*;

import java.math.BigDecimal;

// Thực thể loại dụng cụ cho thuê.
@Entity
@Table(name = "equipment_types")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EquipmentType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private int totalQuantity;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal rentalPrice;

    @Column(nullable = false)
    private boolean active;

    // Tạo loại dụng cụ mới.
    public EquipmentType(String name, int quantity, BigDecimal price) {
        update(name, quantity, price, true);
    }

    // Cập nhật tên, số lượng, giá thuê và trạng thái dụng cụ.
    public void update(String name, int quantity, BigDecimal price, boolean active) {
        this.name = name.trim();
        this.totalQuantity = quantity;
        this.rentalPrice = price;
        this.active = active;
    }
    @AssertTrue(message = "Invalid EquipmentType business values")
    private boolean isBusinessValid() {
        return totalQuantity >= 0 && rentalPrice != null && rentalPrice.signum() > 0;
    }
}
