# Bài 3 – Design Patterns cho Hotel Booking System

## Package source

```text
src/hotel/
├── app/          # Main.java: chạy minh họa
├── config/       # Singleton: HotelSystemConfig
├── payment/      # Factory Method: Payment, Creator, PaymentFactory, payment classes
├── booking/      # Builder: Booking, BookingBuilder
└── roompackage/  # Prototype: RoomPackage, RoomPackageRegistry
```

## Chạy chương trình

```bash
javac -d out src/hotel/config/*.java src/hotel/payment/*.java src/hotel/booking/*.java src/hotel/roompackage/*.java src/hotel/app/*.java
java -cp out hotel.app.Main
```
