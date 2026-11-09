package vn.edu.sporthub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BookingPageController {
    @GetMapping("/bookings/{id:[0-9]+}")
    public String bookingDetail() {
        return "forward:/index.html";
    }
}
