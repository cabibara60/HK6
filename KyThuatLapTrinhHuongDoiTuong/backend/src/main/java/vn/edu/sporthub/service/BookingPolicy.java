package vn.edu.sporthub.service;

import vn.edu.sporthub.exception.ApiException;

import java.time.*;

// Chính sách thời gian, không truy cập DB hoặc HTTP.
public final class BookingPolicy {
    public static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private BookingPolicy() {}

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

    public static boolean canCancel(Instant start, Instant now) {
        return !now.isAfter(start.minusSeconds(7200));
    }

    public static boolean canCheckIn(Instant start, Instant end, Instant now) {
        return !now.isBefore(start.minusSeconds(900)) && now.isBefore(end);
    }

    public static Instant dayStart(LocalDate date) {
        return date.atStartOfDay(ZONE).toInstant();
    }
}
