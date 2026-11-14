package vn.edu.sporthub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BookingPageController {
    @GetMapping({
        "/login",
        "/register",
        "/forgot-password",
        "/change-password",
        "/bookings",
        "/bookings/{id:[0-9]+}",
        "/rentals",
        "/rentals/mine",
        "/rentals/{id:[0-9]+}",
        "/admin",
        "/admin/rentals",
        "/admin/catalog",
        "/admin/closures"
    })
    public String bookingDetail() {
        return "forward:/index.html";
    }
}
