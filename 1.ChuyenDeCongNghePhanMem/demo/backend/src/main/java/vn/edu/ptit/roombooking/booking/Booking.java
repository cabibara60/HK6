package vn.edu.ptit.roombooking.booking;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import vn.edu.ptit.roombooking.room.Room;
import vn.edu.ptit.roombooking.user.User;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id")
    private User requester;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id")
    private Room room;
    private OffsetDateTime startsAt;
    private OffsetDateTime endsAt;
    private int attendeeCount;
    private String purpose;
    private OffsetDateTime createdAt;

    protected Booking() {}

    public Booking(User requester, Room room, CreateBookingRequest request) {
        this.id = UUID.randomUUID();
        this.requester = requester;
        this.room = room;
        this.startsAt = request.startsAt();
        this.endsAt = request.endsAt();
        this.attendeeCount = request.attendeeCount();
        this.purpose = request.purpose().strip();
        this.createdAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public UUID getId() { return id; }
    public Room getRoom() { return room; }
    public OffsetDateTime getStartsAt() { return startsAt; }
    public OffsetDateTime getEndsAt() { return endsAt; }
    public int getAttendeeCount() { return attendeeCount; }
    public String getPurpose() { return purpose; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
