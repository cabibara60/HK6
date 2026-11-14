package vn.edu.sporthub.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.sporthub.dto.BookingView;
import vn.edu.sporthub.dto.CatalogInput.ClosureInput;
import vn.edu.sporthub.dto.CatalogInput.CourtInput;
import vn.edu.sporthub.dto.CatalogInput.EquipmentInput;
import vn.edu.sporthub.dto.PageResponse;
import vn.edu.sporthub.constant.enums.BookingStatus;
import vn.edu.sporthub.security.AccountPrincipal;
import vn.edu.sporthub.service.BookingQueryService;
import vn.edu.sporthub.service.BookingService;
import vn.edu.sporthub.service.CatalogService;
import vn.edu.sporthub.service.DashboardService;
import vn.edu.sporthub.service.PaymentService;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final CatalogService catalog;
    private final BookingService commands;
    private final BookingQueryService queries;
    private final PaymentService payments;
    private final DashboardService service;

    @GetMapping("/courts")
    List<CatalogService.CourtView> adminCourts() {
        return catalog.courts(true);
    }

    @PostMapping("/courts")
    CatalogService.CourtView addCourt(@Valid @RequestBody CourtInput input) {
        return catalog.saveCourt(null, input);
    }

    @PatchMapping("/courts/{id}")
    CatalogService.CourtView editCourt(
            @PathVariable Long id, @Valid @RequestBody CourtInput input) {
        return catalog.saveCourt(id, input);
    }

    @GetMapping("/equipment-types")
    List<CatalogService.EquipmentView> adminEquipment() {
        return catalog.equipment(true);
    }

    @PostMapping("/equipment-types")
    CatalogService.EquipmentView addEquipment(@Valid @RequestBody EquipmentInput input) {
        return catalog.saveEquipment(null, input);
    }

    @PatchMapping("/equipment-types/{id}")
    CatalogService.EquipmentView editEquipment(
            @PathVariable Long id, @Valid @RequestBody EquipmentInput input) {
        return catalog.saveEquipment(id, input);
    }

    @GetMapping("/court-closures")
    List<CatalogService.ClosureView> closures(
            @RequestParam Long courtId, @RequestParam LocalDate date) {
        return catalog.closures(courtId, date);
    }

    @PostMapping("/court-closures")
    CatalogService.ClosureView close(
            @AuthenticationPrincipal AccountPrincipal user,
            @Valid @RequestBody ClosureInput input) {
        return catalog.close(user.id(), input);
    }

    @DeleteMapping("/court-closures/{id}")
    void open(@PathVariable Long id) {
        catalog.open(id);
    }

    @GetMapping("/bookings")
    PageResponse<BookingView.Summary> admin(
            @AuthenticationPrincipal AccountPrincipal actor,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return queries.list(actor, date, status, page, size);
    }

    @PostMapping("/bookings/{id}/check-in")
    BookingView checkIn(@AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return commands.checkIn(actor, id);
    }

    @PostMapping("/bookings/{id}/return-equipment")
    BookingView returned(@AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return commands.returnEquipment(actor, id);
    }

    @PostMapping("/bookings/{id}/complete")
    BookingView complete(@AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return commands.complete(actor, id);
    }

    @PostMapping("/bookings/{id}/collect-cash")
    PaymentService.Receipt collect(@AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return payments.collect(actor.id(), id);
    }

    @PostMapping("/bookings/{id}/confirm-sepay")
    PaymentService.Receipt confirmSepay(@AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return payments.confirmSepay(actor, id);
    }

    @GetMapping("/summary")
    public DashboardService.Summary summary(@RequestParam(required = false) LocalDate date) {
        return service.summary(date);
    }
}
