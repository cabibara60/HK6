package hotel.booking;

import java.time.LocalDate;
import java.util.List;

public final class Booking {
    private final String customer, hotel, room, discountCode, paymentMethod, note;
    private final LocalDate checkIn, checkOut;
    private final int guests;
    private final List<String> extraServices;

    Booking(BookingBuilder b) {
        customer=b.customer; hotel=b.hotel; room=b.room; checkIn=b.checkIn; checkOut=b.checkOut;
        guests=b.guests; extraServices=List.copyOf(b.extraServices); discountCode=b.discountCode;
        paymentMethod=b.paymentMethod; note=b.note;
    }
    public String summary() {
        return customer + " | " + hotel + " | " + room + " | " + checkIn + " -> " + checkOut
            + " | guests=" + guests + " | services=" + extraServices + " | discount=" + discountCode
            + " | payment=" + paymentMethod + (note.isBlank() ? "" : " | note=" + note);
    }
}
