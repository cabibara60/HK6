package vn.edu.sporthub.controller;

import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.sporthub.dto.BookingView;
import vn.edu.sporthub.dto.PageResponse;
import vn.edu.sporthub.dto.request.RentalRequest;
import vn.edu.sporthub.constant.enums.BookingStatus;
import vn.edu.sporthub.security.AccountPrincipal;
import vn.edu.sporthub.service.AvailabilityService;
import vn.edu.sporthub.service.BookingQueryService;
import vn.edu.sporthub.service.BookingService;

// Controller xử lý luồng thuê dụng cụ độc lập.
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RentalController {
    private final BookingService commands;
    private final BookingQueryService queries;
    private final AvailabilityService availability;

    // Lấy các khung giờ và số lượng dụng cụ còn trống theo ngày.
    @GetMapping("/rentals/slots")
    public List<AvailabilityService.Slot> slots(@RequestParam LocalDate date) {
        return availability.slots(null, date);
    }

    // Tạo đơn thuê dụng cụ mới.
    @PostMapping("/rentals")
    public ResponseEntity<BookingView> create(@AuthenticationPrincipal AccountPrincipal actor,
                                              @Valid @RequestBody RentalRequest request) {
        var result = commands.createRental(actor, request);
        return ResponseEntity.status(result.created() ? 201 : 200).body(result.booking());
    }

    // Lấy danh sách đơn thuê dụng cụ của khách hàng hiện tại.
    @GetMapping("/rentals/mine")
    public PageResponse<BookingView.Summary> mine(
            @AuthenticationPrincipal AccountPrincipal actor,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return queries.list(actor, null, null, page, size, true);
    }

    // Lấy danh sách đơn thuê dụng cụ theo ngày và trạng thái cho admin.
    @GetMapping("/admin/rentals")
    public PageResponse<BookingView.Summary> list(
            @AuthenticationPrincipal AccountPrincipal actor,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return queries.list(actor, date, status, page, size, true);
    }
}
