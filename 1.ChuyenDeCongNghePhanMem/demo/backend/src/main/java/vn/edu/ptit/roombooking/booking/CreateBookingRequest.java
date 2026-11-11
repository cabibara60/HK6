package vn.edu.ptit.roombooking.booking;

import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateBookingRequest(
        @NotNull(message = "Vui lòng chọn phòng.") UUID roomId,
        @NotNull(message = "Vui lòng nhập thời gian bắt đầu.") OffsetDateTime startsAt,
        @NotNull(message = "Vui lòng nhập thời gian kết thúc.") OffsetDateTime endsAt,
        @NotNull(message = "Vui lòng nhập số người.")
        @Min(value = 1, message = "Số người phải lớn hơn 0.") Integer attendeeCount,
        @NotBlank(message = "Vui lòng nhập mục đích sử dụng.")
        @Size(max = 200, message = "Mục đích tối đa 200 ký tự.") String purpose
) {}
