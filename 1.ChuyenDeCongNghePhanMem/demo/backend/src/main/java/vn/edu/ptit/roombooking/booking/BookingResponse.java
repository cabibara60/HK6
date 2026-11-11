package vn.edu.ptit.roombooking.booking;

import java.time.OffsetDateTime;
import java.util.UUID;

public record BookingResponse(UUID bookingId, UUID roomId, String roomCode,
                              OffsetDateTime startsAt, OffsetDateTime endsAt,
                              int attendeeCount, String purpose, OffsetDateTime createdAt) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(booking.getId(), booking.getRoom().getId(),
                booking.getRoom().getCode(), booking.getStartsAt(), booking.getEndsAt(),
                booking.getAttendeeCount(), booking.getPurpose(), booking.getCreatedAt());
    }
}
