package vn.edu.sporthub.court;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public final class CatalogInput {
    private CatalogInput() {}

    public record CourtInput(
            @NotBlank @Size(max = 100) String name,
            @Size(max = 500) String imageUrl,
            @NotNull @DecimalMin("1") @Digits(integer = 14, fraction = 0) BigDecimal hourlyPrice,
            @NotNull Boolean active) {}

    public record EquipmentInput(
            @NotBlank @Size(max = 100) String name,
            @NotNull @Min(0) @Max(100000) Integer totalQuantity,
            @NotNull @DecimalMin("1") @Digits(integer = 14, fraction = 0) BigDecimal rentalPrice,
            @NotNull Boolean active) {}

    public record ClosureInput(
            @NotNull @Positive Long courtId,
            @NotNull OffsetDateTime startsAt,
            @NotNull OffsetDateTime endsAt,
            @NotBlank @Size(max = 500) String reason) {}
}
