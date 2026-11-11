package vn.edu.ptit.roombooking.booking;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.ptit.roombooking.common.ApiException;
import vn.edu.ptit.roombooking.room.RoomRepository;
import vn.edu.ptit.roombooking.user.UserRepository;

@RestController
@RequestMapping("/api")
public class BookingController {
    private final BookingService service;
    private final RoomRepository rooms;
    private final UserRepository users;
    private final UUID requesterId;

    public BookingController(BookingService service, RoomRepository rooms, UserRepository users,
                             @Value("${demo.requester-id}") UUID requesterId) {
        this.service = service;
        this.rooms = rooms;
        this.users = users;
        this.requesterId = requesterId;
    }

    @PostMapping("/bookings")
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody CreateBookingRequest request) {
        return ResponseEntity.status(201).body(service.createBooking(request));
    }

    @GetMapping("/rooms")
    public List<RoomResponse> listRooms() {
        return rooms.findByActiveTrueOrderByCodeAsc().stream()
                .map(room -> new RoomResponse(room.getId(), room.getCode(), room.getCapacity())).toList();
    }

    @GetMapping("/profile")
    public ProfileResponse profile() {
        var user = users.findById(requesterId).orElseThrow(() ->
                new ApiException(500, "INTERNAL_ERROR", "Chưa cấu hình hồ sơ người đặt mẫu."));
        return new ProfileResponse(user.getFullName());
    }

    @GetMapping("/bookings")
    public List<BookingResponse> listBookings(@RequestParam UUID roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.listForDate(roomId, date);
    }

    public record RoomResponse(UUID id, String code, int capacity) {}
    public record ProfileResponse(String fullName) {}
}
