package hotel.app;

import hotel.booking.Booking;
import hotel.booking.BookingBuilder;
import hotel.config.HotelSystemConfig;
import hotel.payment.PaymentCreator;
import hotel.payment.PaymentFactory;
import hotel.roompackage.RoomPackage;
import hotel.roompackage.RoomPackageRegistry;

import java.time.LocalDate;
import java.util.Scanner;

public final class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final RoomPackageRegistry registry = new RoomPackageRegistry();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMainMenu();
            System.out.print("Nhập lựa chọn của bạn [0-5]: ");
            String choice = scanner.nextLine().trim();
            System.out.println();

            switch (choice) {
                case "1" -> handleSingletonConfig();
                case "2" -> handleBookingBuilder();
                case "3" -> handlePaymentFactory();
                case "4" -> handleRoomPackagePrototype();
                case "5" -> handleFullDemo();
                case "0" -> {
                    System.out.println("END");
                    running = false;
                }
                default -> System.out.println("Lựa chọn không hợp lệ, vui lòng chọn số từ 0 đến 5!\n");
            }

            if (running) {
                System.out.print("\nNhấn [Enter] để quay lại.");
                scanner.nextLine();
                System.out.println("\n");
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║            HỆ THỐNG ĐẶT PHÒNG KHÁCH SẠN                    ║");
        System.out.println("║         (Quản lý mẫu thiết kế Creational Patterns)         ║");
        System.out.println("╠════════════════════════════════════════════════════════════╣");
        System.out.println("║  [1] Xem cấu hình hệ thống      (Singleton Pattern)        ║");
        System.out.println("║  [2] Tạo đơn đặt phòng mới      (Builder Pattern)          ║");
        System.out.println("║  [3] Thanh toán dịch vụ         (Factory Method Pattern)   ║");
        System.out.println("║  [4] Nhân bản & tùy chỉnh gói   (Prototype Pattern)        ║");
        System.out.println("║  [5] Chạy Demo tự động 4 mẫu                               ║");
        System.out.println("║  [0] Thoát ứng dụng                                        ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
    }

    private static void handleSingletonConfig() {
        System.out.println("--- [1] SINGLETON PATTERN: CẤU HÌNH HỆ THỐNG KHÁCH SẠN ---");
        HotelSystemConfig configA = HotelSystemConfig.getInstance();
        HotelSystemConfig configB = HotelSystemConfig.getInstance();

        System.out.println("  • Tên hệ thống: " + configA.getSystemName());
        System.out.println("  • Thuế VAT: " + (configA.getVatRate() * 100) + "%");
        System.out.println("  • Phí dịch vụ: " + (configA.getServiceFeeRate() * 100) + "%");
        System.out.println("  • Giờ Check-in quy định: " + configA.getDefaultCheckIn());
        System.out.println("  • Giờ Check-out quy định: " + configA.getDefaultCheckOut());
        System.out.println("\nKiểm tra tính duy nhất (configA == configB): " + (configA == configB));
    }

    private static void handleBookingBuilder() {
        System.out.println("--- [2] BUILDER PATTERN: TẠO ĐƠN ĐẶT PHÒNG LINH HOẠT ---");
        System.out.print("Nhập tên khách hàng [Enter lấy mặc định: Nguyen Van A]: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = "Nguyen Van A";

        System.out.println("Chọn loại phòng:");
        System.out.println("  [1] Standard Room");
        System.out.println("  [2] Deluxe Room");
        System.out.println("  [3] Suite Room");
        System.out.print("👉 Chọn phòng [1-3, mặc định 2]: ");
        String roomChoice = scanner.nextLine().trim();
        String room = switch (roomChoice) {
            case "1" -> "Standard Room";
            case "3" -> "Suite Room";
            default -> "Deluxe Room";
        };

        System.out.print("Nhập số khách [mặc định 2]: ");
        String guestsInput = scanner.nextLine().trim();
        int guests = 2;
        try {
            if (!guestsInput.isEmpty()) guests = Integer.parseInt(guestsInput);
            if (guests < 1) guests = 1;
        } catch (NumberFormatException ignored) {
        }

        System.out.print("Nhập số đêm lưu trú [mặc định 2]: ");
        String nightsInput = scanner.nextLine().trim();
        int nights = 2;
        try {
            if (!nightsInput.isEmpty()) nights = Integer.parseInt(nightsInput);
            if (nights < 1) nights = 1;
        } catch (NumberFormatException ignored) {
        }

        LocalDate checkIn = LocalDate.now();
        LocalDate checkOut = checkIn.plusDays(nights);

        System.out.print("Thêm dịch vụ đi kèm (VD: Breakfast, Airport Pickup) [Enter để bỏ qua]: ");
        String extra = scanner.nextLine().trim();

        System.out.print("Phương thức thanh toán [1: Tiền mặt, 2: Thẻ tín dụng, 3: Ví điện tử, mặc định 2]: ");
        String payChoice = scanner.nextLine().trim();
        String payment = switch (payChoice) {
            case "1" -> "cash";
            case "3" -> "ewallet";
            default -> "credit_card";
        };

        BookingBuilder builder = new BookingBuilder()
                .setCustomer(name)
                .setRoom(room)
                .setGuests(guests)
                .setCheckIn(checkIn)
                .setCheckOut(checkOut)
                .setPayment(payment)
                .setDiscountCode("HOTEL10");

        if (!extra.isEmpty()) {
            builder.addService(extra);
        }

        Booking booking = builder.build();
        System.out.println("\n✔ ĐẶT PHÒNG THÀNH CÔNG (Khởi tạo qua BookingBuilder):");
        System.out.println("  " + booking.summary());
    }

    private static void handlePaymentFactory() {
        System.out.println("--- [3] FACTORY METHOD PATTERN: XỬ LÝ THANH TOÁN ---");
        System.out.println("Chọn phương thức thanh toán:");
        System.out.println("  [1] Tiền mặt (Cash)");
        System.out.println("  [2] Thẻ tín dụng (Credit Card)");
        System.out.println("  [3] Ví điện tử (E-Wallet)");
        System.out.print("👉 Chọn phương thức [1-3, mặc định 1]: ");
        String opt = scanner.nextLine().trim();

        String method = switch (opt) {
            case "2" -> "credit_card";
            case "3" -> "ewallet";
            default -> "cash";
        };

        double amount = 3_000_000; // Số tiền thanh toán mẫu
        PaymentCreator paymentCreator = PaymentFactory.creatorFor(method);
        String logResult = paymentCreator.process(amount);

        System.out.println("\n✔ LOG GIAO DỊCH THÀNH CÔNG:");
        System.out.println("  • Phương thức: " + method);
        System.out.println("  • Kết quả: " + logResult);
    }

    private static void handleRoomPackagePrototype() {
        System.out.println("--- [4] PROTOTYPE PATTERN: NHÂN BẢN GÓI PHÒNG ---");
        System.out.println("Các gói phòng mẫu hiện có (Prototypes):");
        System.out.println("  [1] standard : " + registry.prototype("standard").summary());
        System.out.println("  [2] business : " + registry.prototype("business").summary());
        System.out.println("  [3] family   : " + registry.prototype("family").summary());

        System.out.print("👉 Chọn gói muốn nhân bản [1-3, mặc định 2]: ");
        String pkgChoice = scanner.nextLine().trim();
        String pkgKey = switch (pkgChoice) {
            case "1" -> "standard";
            case "3" -> "family";
            default -> "business";
        };

        RoomPackage prototype = registry.prototype(pkgKey);
        RoomPackage cloned = registry.create(pkgKey);

        System.out.print("Thêm dịch vụ cho bản sao [Enter lấy mặc định: Late Checkout]: ");
        String extraService = scanner.nextLine().trim();
        if (extraService.isEmpty()) extraService = "Late Checkout";
        cloned.addService(extraService);

        System.out.println("\n✔ KẾT QUẢ SAU KHI NHÂN BẢN (CLONE):");
        System.out.println("  • Gói gốc (Prototype): " + prototype.summary());
        System.out.println("  • Gói sao chép (Clone): " + cloned.summary());
        System.out.println("  • Đối tượng độc lập trong bộ nhớ (prototype != clone): " + (prototype != cloned));
    }

    private static void handleFullDemo() {
        System.out.println("--- [5] CHẠY TỰ ĐỘNG TOÀN BỘ 4 DESIGN PATTERNS ---");

        System.out.println("=== 1. SINGLETON ===");
        HotelSystemConfig configA = HotelSystemConfig.getInstance();
        HotelSystemConfig configB = HotelSystemConfig.getInstance();
        System.out.println(configA.getSystemName() + " | VAT=" + (configA.getVatRate() * 100) + "% | Service fee=" + (configA.getServiceFeeRate() * 100) + "%");
        System.out.println("Same instance: " + (configA == configB));

        System.out.println("\n=== 2. BUILDER ===");
        Booking basic = new BookingBuilder().setCustomer("Nguyen Van A").setRoom("Standard Room")
                .setCheckIn(LocalDate.of(2026, 10, 10)).setCheckOut(LocalDate.of(2026, 10, 12))
                .setPayment("credit_card").build();
        Booking full = new BookingBuilder().setCustomer("Tran Thi B").setRoom("Deluxe Room")
                .setCheckIn(LocalDate.of(2026, 11, 1)).setCheckOut(LocalDate.of(2026, 11, 4)).setGuests(2)
                .addService("Breakfast").addService("Airport Pickup").setDiscountCode("HOTEL10")
                .setPayment("ewallet").setNote("High floor").build();
        System.out.println("Booking 1: " + basic.summary());
        System.out.println("Booking 2: " + full.summary());

        System.out.println("\n=== 3. FACTORY METHOD ===");
        PaymentCreator paymentCreator = PaymentFactory.creatorFor("credit_card");
        System.out.println(paymentCreator.process(3_000_000));

        System.out.println("\n=== 4. PROTOTYPE ===");
        RoomPackage prototype = registry.prototype("business");
        RoomPackage clone = registry.create("business");
        clone.addService("Late Checkout");
        System.out.println("Prototype: " + prototype.summary());
        System.out.println("Clone:     " + clone.summary());
        System.out.println("Different objects: " + (prototype != clone));
    }
}
