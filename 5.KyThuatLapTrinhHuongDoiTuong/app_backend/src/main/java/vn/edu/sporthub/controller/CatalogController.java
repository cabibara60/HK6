package vn.edu.sporthub.controller;


import vn.edu.sporthub.service.AvailabilityService;
import vn.edu.sporthub.service.CatalogService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;


import java.time.*;
import java.util.List;

// Controller công khai trả về danh sách sân, dụng cụ và khung giờ trống.
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogController {
    private final CatalogService catalog;
    private final AvailabilityService availability;

    // Lấy danh sách sân đang mở hoạt động.
    @GetMapping("/courts")
    List<CatalogService.CourtView> courts() {
        return catalog.courts(false);
    }

    // Lấy chi tiết một sân theo ID.
    @GetMapping("/courts/{id}")
    CatalogService.CourtView court(@PathVariable Long id) {
        return catalog.court(id);
    }

    // Lấy lịch khung giờ trống và tồn dụng cụ của sân theo ngày.
    @GetMapping("/courts/{id}/availability")
    List<AvailabilityService.Slot> availability(
            @PathVariable Long id, @RequestParam LocalDate date) {
        return availability.slots(id, date);
    }

    // Lấy danh sách loại dụng cụ đang cho thuê.
    @GetMapping("/equipment-types")
    List<CatalogService.EquipmentView> equipment() {
        return catalog.equipment(false);
    }

}
