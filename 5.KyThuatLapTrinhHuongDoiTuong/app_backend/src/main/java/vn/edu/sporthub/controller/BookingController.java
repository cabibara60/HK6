package vn.edu.sporthub.controller;

import vn.edu.sporthub.dto.BookingRequest;
import vn.edu.sporthub.dto.BookingView;
import vn.edu.sporthub.service.BookingQueryService;
import vn.edu.sporthub.service.BookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.sporthub.security.AccountPrincipal;
import vn.edu.sporthub.dto.PageResponse;


// Controller xử lý đặt sân, xem chi tiết và hủy đơn.
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService commands;
    private final BookingQueryService queries;

    // DTO nhận lý do hủy đơn.
    record Cancel(@Size(max = 500) String reason) {
    }

    // Tạo đơn đặt sân mới.
    @PostMapping("/bookings")
    ResponseEntity<BookingView> create(
            @AuthenticationPrincipal AccountPrincipal actor,
            @Valid @RequestBody BookingRequest request) {
        var result = commands.create(actor, request);
        return ResponseEntity.status(result.created() ? 201 : 200).body(result.booking());
    }

    // Xem chi tiết đơn theo ID.
    @GetMapping("/bookings/{id}")
    BookingView detail(@AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return queries.detail(actor, id);
    }

    // Lấy danh sách đơn đặt sân của khách hàng hiện tại.
    @GetMapping("/bookings/mine")
    PageResponse<BookingView.Summary> mine(
            @AuthenticationPrincipal AccountPrincipal actor,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return queries.list(actor, null, null, page, size);
    }

    // Hủy đơn đặt sân hoặc thuê dụng cụ.
    @PostMapping("/bookings/{id}/cancel")
    BookingView cancel(
            @AuthenticationPrincipal AccountPrincipal actor,
            @PathVariable Long id,
            @Valid @RequestBody Cancel body) {
        return commands.cancel(actor, id, body.reason());
    }

}
