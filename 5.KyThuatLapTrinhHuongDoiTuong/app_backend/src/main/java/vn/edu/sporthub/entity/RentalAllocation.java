package vn.edu.sporthub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;

import lombok.*;

import java.math.BigDecimal;

// Thực thể một dòng dụng cụ thuê trong đơn đặt.
@Entity
@Table(name = "rental_allocations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RentalAllocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Column(nullable = false)
    private Long equipmentTypeId;

    @Column(nullable = false, length = 100)
    private String equipmentNameSnapshot;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal unitPriceSnapshot;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal lineTotal;

    @Column(nullable = false)
    private int handedOverQuantity;

    @Column(nullable = false)
    private int returnedQuantity;

    // Khởi tạo dòng thuê dụng cụ và lưu snapshot giá.
    RentalAllocation(Booking booking, EquipmentType type, int quantity) {
        this.booking = booking;
        this.equipmentTypeId = type.getId();
        this.equipmentNameSnapshot = type.getName();
        this.quantity = quantity;
        this.unitPriceSnapshot = type.getRentalPrice();
        this.lineTotal = unitPriceSnapshot.multiply(BigDecimal.valueOf(quantity));
    }

    // Đánh dấu đã giao đủ số lượng dụng cụ.
    void handOver() {
        handedOverQuantity = quantity;
    }

    // Đánh dấu đã nhận trả toàn bộ dụng cụ đã giao.
    void returnAll() {
        returnedQuantity = handedOverQuantity;
    }

    // Kiểm tra dòng thuê này đã trả đủ số lượng chưa.
    boolean isReturned() {
        return returnedQuantity == quantity;
    }
    @AssertTrue(message = "Invalid RentalAllocation business values")
    private boolean isBusinessValid() {
        return quantity > 0 && unitPriceSnapshot != null && unitPriceSnapshot.signum() > 0
                && lineTotal != null && lineTotal.compareTo(unitPriceSnapshot.multiply(BigDecimal.valueOf(quantity))) == 0
                && returnedQuantity >= 0 && returnedQuantity <= handedOverQuantity && handedOverQuantity <= quantity
                && (handedOverQuantity == 0 || handedOverQuantity == quantity)
                && (returnedQuantity == 0 || returnedQuantity == quantity);
    }
}
