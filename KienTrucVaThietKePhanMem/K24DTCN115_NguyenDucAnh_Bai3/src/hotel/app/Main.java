package hotel.app;

import hotel.booking.Booking;
import hotel.booking.BookingBuilder;
import hotel.config.HotelSystemConfig;
import hotel.payment.PaymentCreator;
import hotel.payment.PaymentFactory;
import hotel.roompackage.RoomPackage;
import hotel.roompackage.RoomPackageRegistry;

import java.time.LocalDate;

public final class Main {
    public static void main(String[] args) {
        HotelSystemConfig configA = HotelSystemConfig.getInstance();
        HotelSystemConfig configB = HotelSystemConfig.getInstance();
        System.out.println("=== SINGLETON ===");
        System.out.println(configA.getSystemName() + " | VAT=" + (configA.getVatRate() * 100) + "% | Service fee=" + (configA.getServiceFeeRate() * 100) + "%");
        System.out.println("Check-in=" + configA.getDefaultCheckIn() + " | Check-out=" + configA.getDefaultCheckOut());
        System.out.println("Same instance: " + (configA == configB));

        Booking basic = new BookingBuilder().setCustomer("Nguyen Van A").setRoom("Standard Room")
                .setCheckIn(LocalDate.of(2026, 10, 10)).setCheckOut(LocalDate.of(2026, 10, 12))
                .setPayment("credit_card").build();
        Booking full = new BookingBuilder().setCustomer("Tran Thi B").setRoom("Deluxe Room")
                .setCheckIn(LocalDate.of(2026, 11, 1)).setCheckOut(LocalDate.of(2026, 11, 4)).setGuests(2)
                .addService("Breakfast").addService("Airport Pickup").setDiscountCode("HOTEL10")
                .setPayment("ewallet").setNote("High floor").build();
        System.out.println("\n=== BUILDER ===");
        System.out.println("Booking 1: " + basic.summary());
        System.out.println("Booking 2: " + full.summary());

        PaymentCreator paymentCreator = PaymentFactory.creatorFor("credit_card");
        System.out.println("\n=== FACTORY METHOD ===");
        System.out.println(paymentCreator.process(3_000_000));

        RoomPackageRegistry registry = new RoomPackageRegistry();
        RoomPackage prototype = registry.prototype("business");
        RoomPackage clone = registry.create("business");
        clone.addService("Late Checkout");
        System.out.println("\n=== PROTOTYPE ===");
        System.out.println("Prototype: " + prototype.summary());
        System.out.println("Clone:     " + clone.summary());
        System.out.println("Different objects: " + (prototype != clone));
    }
}
