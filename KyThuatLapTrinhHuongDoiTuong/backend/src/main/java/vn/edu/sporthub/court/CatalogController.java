package vn.edu.sporthub.court;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import vn.edu.sporthub.auth.AccountPrincipal;
import vn.edu.sporthub.court.CatalogInput.*;

import java.time.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogController {
    private final CatalogService catalog;
    private final AvailabilityService availability;

    @GetMapping("/courts")
    List<CatalogService.CourtView> courts() {
        return catalog.courts(false);
    }

    @GetMapping("/courts/{id}")
    CatalogService.CourtView court(@PathVariable Long id) {
        return catalog.court(id);
    }

    @GetMapping("/courts/{id}/availability")
    List<AvailabilityService.Slot> availability(
            @PathVariable Long id, @RequestParam LocalDate date) {
        return availability.slots(id, date);
    }

    @GetMapping("/equipment-types")
    List<CatalogService.EquipmentView> equipment() {
        return catalog.equipment(false);
    }

    @GetMapping("/admin/courts")
    List<CatalogService.CourtView> adminCourts() {
        return catalog.courts(true);
    }

    @PostMapping("/admin/courts")
    CatalogService.CourtView addCourt(@Valid @RequestBody CourtInput input) {
        return catalog.saveCourt(null, input);
    }

    @PatchMapping("/admin/courts/{id}")
    CatalogService.CourtView editCourt(
            @PathVariable Long id, @Valid @RequestBody CourtInput input) {
        return catalog.saveCourt(id, input);
    }

    @GetMapping("/admin/equipment-types")
    List<CatalogService.EquipmentView> adminEquipment() {
        return catalog.equipment(true);
    }

    @PostMapping("/admin/equipment-types")
    CatalogService.EquipmentView addEquipment(@Valid @RequestBody EquipmentInput input) {
        return catalog.saveEquipment(null, input);
    }

    @PatchMapping("/admin/equipment-types/{id}")
    CatalogService.EquipmentView editEquipment(
            @PathVariable Long id, @Valid @RequestBody EquipmentInput input) {
        return catalog.saveEquipment(id, input);
    }

    @GetMapping("/admin/court-closures")
    List<CatalogService.ClosureView> closures(
            @RequestParam Long courtId, @RequestParam LocalDate date) {
        return catalog.closures(courtId, date);
    }

    @PostMapping("/admin/court-closures")
    CatalogService.ClosureView close(
            @AuthenticationPrincipal AccountPrincipal user,
            @Valid @RequestBody ClosureInput input) {
        return catalog.close(user.id(), input);
    }

    @DeleteMapping("/admin/court-closures/{id}")
    void open(@PathVariable Long id) {
        catalog.open(id);
    }
}
