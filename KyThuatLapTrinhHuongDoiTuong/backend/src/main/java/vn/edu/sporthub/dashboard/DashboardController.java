package vn.edu.sporthub.dashboard;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService service;

    @GetMapping("/summary")
    public DashboardService.Summary summary(@RequestParam(required = false) LocalDate date) {
        return service.summary(date);
    }
}
