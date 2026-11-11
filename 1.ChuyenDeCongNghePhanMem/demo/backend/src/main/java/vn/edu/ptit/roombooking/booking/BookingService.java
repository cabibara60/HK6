package vn.edu.ptit.roombooking.booking;

import java.time.*;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ptit.roombooking.common.ApiException;
import vn.edu.ptit.roombooking.room.Room;
import vn.edu.ptit.roombooking.room.RoomRepository;
import vn.edu.ptit.roombooking.user.User;
import vn.edu.ptit.roombooking.user.UserRepository;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final UserRepository users;
    private final UUID requesterId;

    public BookingService(BookingRepository bookings, RoomRepository rooms, UserRepository users,
                          @Value("${demo.requester-id}") UUID requesterId) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.users = users;
        this.requesterId = requesterId;
    }

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        if (!request.startsAt().isAfter(OffsetDateTime.now(ZoneOffset.UTC))) {
            throw ApiException.field("startsAt", "Thời gian bắt đầu phải ở trong tương lai.");
        }
        if (!request.endsAt().isAfter(request.startsAt())) {
            throw ApiException.field("endsAt", "Kết thúc phải sau thời gian bắt đầu.");
        }
        if (request.purpose().strip().isEmpty()) {
            throw ApiException.field("purpose", "Vui lòng nhập mục đích sử dụng.");
        }
        Room room = findRoom(request.roomId());
        if (!room.isActive()) {
            throw new ApiException(409, "ROOM_INACTIVE", "Phòng đã ngừng hoạt động. Vui lòng chọn phòng khác.");
        }
        if (request.attendeeCount() > room.getCapacity()) {
            throw ApiException.field("attendeeCount", "Phòng " + room.getCode()
                    + " chỉ có sức chứa " + room.getCapacity() + " người.");
        }
        User requester = users.findById(requesterId).orElseThrow(() ->
                new ApiException(500, "INTERNAL_ERROR", "Chưa cấu hình hồ sơ người đặt mẫu."));
        Booking booking = bookings.saveAndFlush(new Booking(requester, room, request));
        // PostgreSQL's exclusion constraint protects concurrent requests, not a read-before-write check.
        return BookingResponse.from(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> listForDate(UUID roomId, LocalDate date) {
        findRoom(roomId);
        ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");
        OffsetDateTime start = date.atStartOfDay(zone).toOffsetDateTime();
        OffsetDateTime end = date.plusDays(1).atStartOfDay(zone).toOffsetDateTime();
        return bookings.findByRoomIdAndStartsAtLessThanAndEndsAtGreaterThanOrderByStartsAt(roomId, end, start)
                .stream().map(BookingResponse::from).toList();
    }

    private Room findRoom(UUID id) {
        return rooms.findById(id).orElseThrow(() ->
                new ApiException(404, "ROOM_NOT_FOUND", "Không tìm thấy phòng đã chọn."));
    }
}
