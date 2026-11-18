package vn.edu.ptit.garage.appointment;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class AppointmentInput {
    private AppointmentInput() {}
    public record Create(@Positive long vehicleId,@NotEmpty @Size(max=10) List<@Positive Long> serviceIds,
        @NotNull Instant startAt,@Size(max=1000) String note) {}
    public record StaffCreate(@Positive long customerId,@Positive long vehicleId,@NotEmpty @Size(max=10) List<@Positive Long> serviceIds,
        @NotNull Instant startAt,@Size(max=1000) String note) {}
    public record Reschedule(@NotNull Instant startAt,@Min(0) int expectedVersion,@Size(max=1000) String reason) {}
    public record Cancel(@Min(0) int expectedVersion,@NotBlank @Size(max=1000) String reason) {}
    public record Assignment(@Positive long technicianId,@Min(0) int expectedVersion) {}
    public record Transition(@NotBlank String status,@Min(0) int expectedVersion,@Size(max=2000) String note) {}
    public record Extension(@Min(0) int expectedVersion,@NotNull Instant endAt,@NotBlank @Size(max=1000) String reason) {}
}
