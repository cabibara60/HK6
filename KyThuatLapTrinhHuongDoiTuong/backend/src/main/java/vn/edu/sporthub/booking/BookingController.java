package vn.edu.sporthub.booking;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import vn.edu.sporthub.auth.AccountPrincipal;
import vn.edu.sporthub.common.PageResponse;
import vn.edu.sporthub.payment.PaymentService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService commands;
    private final BookingQueryService queries;
    private final PaymentService payments;

    record Cancel(@Size(max = 500) String reason) {}

    @PostMapping("/bookings")
    ResponseEntity<BookingView> create(
            @AuthenticationPrincipal AccountPrincipal actor,
            @Valid @RequestBody BookingRequest request) {
        var result = commands.create(actor, request);
        return ResponseEntity.status(result.created() ? 201 : 200).body(result.booking());
    }

    @GetMapping("/bookings/{id}")
    BookingView detail(@AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return queries.detail(actor, id);
    }

    @GetMapping("/bookings/mine")
    PageResponse<BookingView.Summary> mine(
            @AuthenticationPrincipal AccountPrincipal actor,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return queries.list(actor, null, null, page, size);
    }

    @GetMapping("/admin/bookings")
    PageResponse<BookingView.Summary> admin(
            @AuthenticationPrincipal AccountPrincipal actor,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return queries.list(actor, date, status, page, size);
    }

    @PostMapping("/bookings/{id}/cancel")
    BookingView cancel(
            @AuthenticationPrincipal AccountPrincipal actor,
            @PathVariable Long id,
            @Valid @RequestBody Cancel body) {
        return commands.cancel(actor, id, body.reason());
    }

    @PostMapping("/admin/bookings/{id}/check-in")
    BookingView checkIn(@AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return commands.checkIn(actor, id);
    }

    @PostMapping("/admin/bookings/{id}/return-equipment")
    BookingView returned(@AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return commands.returnEquipment(actor, id);
    }

    @PostMapping("/admin/bookings/{id}/complete")
    BookingView complete(@AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return commands.complete(actor, id);
    }

    @PostMapping("/admin/bookings/{id}/collect-cash")
    PaymentService.Receipt collect(
            @AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return payments.collect(actor.id(), id);
    }
}
