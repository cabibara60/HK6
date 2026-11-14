package vn.edu.sporthub.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.OffsetDateTime;
import java.util.*;

public record BookingRequest(
        @NotNull @Positive Long courtId,
        @NotNull OffsetDateTime startsAt,
        @NotNull @Size(max = 30) List<@NotNull @Valid Item> rentalItems,
        @NotNull UUID requestKey) {

    public record Item(
            @NotNull @Positive Long equipmentTypeId,
            @NotNull @Min(1) @Max(100000) Integer quantity) {
    }
}
