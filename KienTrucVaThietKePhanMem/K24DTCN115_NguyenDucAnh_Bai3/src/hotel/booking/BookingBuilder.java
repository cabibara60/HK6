package hotel.booking;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class BookingBuilder {
    String customer, hotel="Hotel Booking System", room, discountCode="None", paymentMethod, note="";
    LocalDate checkIn, checkOut;
    int guests=1;
    final List<String> extraServices=new ArrayList<>();

    public BookingBuilder setCustomer(String v){customer=v; return this;}
    public BookingBuilder setHotel(String v){hotel=v; return this;}
    public BookingBuilder setRoom(String v){room=v; return this;}
    public BookingBuilder setCheckIn(LocalDate v){checkIn=v; return this;}
    public BookingBuilder setCheckOut(LocalDate v){checkOut=v; return this;}
    public BookingBuilder setGuests(int v){guests=v; return this;}
    public BookingBuilder addService(String v){extraServices.add(v); return this;}
    public BookingBuilder setDiscountCode(String v){discountCode=v; return this;}
    public BookingBuilder setPayment(String v){paymentMethod=v; return this;}
    public BookingBuilder setNote(String v){note=v; return this;}
    public Booking build(){
        if(customer==null || room==null || checkIn==null || checkOut==null || paymentMethod==null)
            throw new IllegalStateException("Missing required booking information");
        if(!checkOut.isAfter(checkIn) || guests<1) throw new IllegalStateException("Invalid date range or guests");
        return new Booking(this);
    }
}
