package vn.edu.sporthub.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

// Nhóm DTO đầu vào quản trị sân, dụng cụ và lịch đóng sân.
public final class CatalogInput {
    private CatalogInput() {}

    // DTO tạo/cập nhật sân.
    public record CourtInput(
            @NotBlank @Size(max = 100) String name,
            @Size(max = 500) String imageUrl,
            @NotNull @DecimalMin("1") @Digits(integer = 14, fraction = 0) BigDecimal hourlyPrice,
            @NotNull Boolean active) {}

    // DTO tạo/cập nhật loại dụng cụ.
    public record EquipmentInput(
            @NotBlank @Size(max = 100) String name,
            @NotNull @Min(0) @Max(100000) Integer totalQuantity,
            @NotNull @DecimalMin("1") @Digits(integer = 14, fraction = 0) BigDecimal rentalPrice,
            @NotNull Boolean active) {}

    // DTO tạo khoảng thời gian đóng sân.
    public record ClosureInput(
            @NotNull @Positive Long courtId,
            @NotNull OffsetDateTime startsAt,
            @NotNull OffsetDateTime endsAt,
            @NotBlank @Size(max = 500) String reason) {}
}
