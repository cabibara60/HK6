package vn.edu.sporthub.controller;


import vn.edu.sporthub.service.AvailabilityService;
import vn.edu.sporthub.service.CatalogService;

import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;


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

}
