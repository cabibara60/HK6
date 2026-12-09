package vn.edu.sporthub.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import vn.edu.sporthub.dto.BookingRequest.Item;

// DTO yêu cầu tạo đơn thuê dụng cụ độc lập.
public record RentalRequest(
        @NotNull OffsetDateTime startsAt,
        @NotNull @Size(min = 1, max = 30) List<@NotNull @Valid Item> rentalItems,
        @NotNull UUID requestKey) {}
