package vn.edu.sporthub.service;

import vn.edu.sporthub.exception.ApiException;

import java.time.*;

// Quy tắc thời gian đặt sân, hủy đơn và nhận sân theo giờ Việt Nam.
public final class BookingPolicy {
    public static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private BookingPolicy() {}

    // Kiểm tra khung giờ đặt hợp lệ (tròn giờ, 06:00-21:00, trong 30 ngày tới).
    public static void validateSlot(Instant start, Instant now) {
        var local = start.atZone(ZONE);
        var today = now.atZone(ZONE).toLocalDate();
        if (!start.isAfter(now)
                || local.getMinute() != 0
                || local.getSecond() != 0
                || local.getNano() != 0
                || local.getHour() < 6
                || local.getHour() > 21
                || local.toLocalDate().isBefore(today)
                || local.toLocalDate().isAfter(today.plusDays(30)))
            throw ApiException.badRequest(
                    "Chọn khung giờ tròn từ 06:00 đến 21:00, trong 30 ngày tới.");
    }

    // Kiểm tra khách hàng còn đủ thời gian hủy đơn (>= 120 phút trước giờ bắt đầu).
    public static boolean canCancel(Instant start, Instant now) {
        return !now.isAfter(start.minusSeconds(7200));
    }

    // Kiểm tra đơn có đang trong khoảng giờ cho phép check-in hay không.
    public static boolean canCheckIn(Instant start, Instant end, Instant now) {
        return !now.isBefore(start.minusSeconds(900)) && now.isBefore(end);
    }

    // Lấy mốc thời gian 00:00:00 đầu ngày theo giờ Việt Nam.
    public static Instant dayStart(LocalDate date) {
        return date.atStartOfDay(ZONE).toInstant();
    }
}
