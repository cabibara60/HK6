package vn.edu.sporthub.dto;

import vn.edu.sporthub.entity.Booking;
import vn.edu.sporthub.constant.enums.BookingStatus;
import vn.edu.sporthub.service.BookingPolicy;
import vn.edu.sporthub.security.AccountPrincipal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

// DTO chi tiết đơn đặt sân hoặc thuê dụng cụ.
public record BookingView(
        Long id,
        String bookingCode,
        Long customerId,
        Long courtId,
        String courtName,
        Instant startsAt,
        Instant endsAt,
        BookingStatus status,
        String paymentStatus,
        BigDecimal courtAmount,
        BigDecimal rentalAmount,
        BigDecimal totalAmount,
        String cancelledReason,
        List<RentalView> rentalItems,
        List<String> availableActions) {
    public record RentalView(
            Long equipmentTypeId,
            String name,
            int quantity,
            int handedOverQuantity,
            int returnedQuantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal) {
    }

    // Chuyển đổi từ Booking sang BookingView và tính các thao tác hợp lệ.
    public static BookingView from(Booking b, boolean paid, boolean pending,
                                   AccountPrincipal actor, Instant now) {
        var actions = new ArrayList<String>();
        if (b.getStatus() == BookingStatus.CONFIRMED
                && !paid
                && (actor.admin() || (!pending && BookingPolicy.canCancel(b.getStartsAt(), now))))
            actions.add("cancel");
        if (actor.admin()) {
            if (pending && (b.getStatus() == BookingStatus.CONFIRMED || b.getStatus() == BookingStatus.CHECKED_IN))
                actions.add("confirm-sepay");
            if (b.getStatus() == BookingStatus.CONFIRMED
                    && BookingPolicy.canCheckIn(b.getStartsAt(), b.getEndsAt(), now))
                actions.add("check-in");
            if (b.getStatus() == BookingStatus.CHECKED_IN) {
                if (!paid && !pending) actions.add("collect-cash");
                if (!b.allReturned()) actions.add("return-equipment");
                if (paid && b.allReturned()) actions.add("complete");
            }
        }
        return new BookingView(
                b.getId(),
                b.getBookingCode(),
                b.getCustomerId(),
                b.getCourtId(),
                b.getCourtNameSnapshot(),
                b.getStartsAt(),
                b.getEndsAt(),
                b.getStatus(),
                paid ? "PAID" : pending && b.getStatus() != BookingStatus.CANCELLED ? "PENDING" : "UNPAID",
                b.getCourtPriceSnapshot(),
                b.getRentalSubtotal(),
                b.getTotalAmount(),
                b.getCancelledReason(),
                b.getRentals().stream()
                        .map(
                                r ->
                                        new RentalView(
                                                r.getEquipmentTypeId(),
                                                r.getEquipmentNameSnapshot(),
                                                r.getQuantity(),
                                                r.getHandedOverQuantity(),
                                                r.getReturnedQuantity(),
                                                r.getUnitPriceSnapshot(),
                                                r.getLineTotal()))
                        .toList(),
                actions);
    }

    // DTO tóm tắt hiển thị trên danh sách đơn.
    public record Summary(
            Long id,
            boolean equipmentRental,
            String bookingCode,
            String courtName,
            Instant createdAt,
            Instant startsAt,
            Instant endsAt,
            BookingStatus status,
            String paymentStatus,
            BigDecimal totalAmount) {

        public static Summary from(Booking b, boolean paid) {
            return new Summary(
                    b.getId(),
                    b.getCourtId() == null,
                    b.getBookingCode(),
                    b.getCourtNameSnapshot(),
                    b.getCreatedAt(),
                    b.getStartsAt(),
                    b.getEndsAt(),
                    b.getStatus(),
                    paid ? "PAID" : "UNPAID",
                    b.getTotalAmount());
        }
    }
}
