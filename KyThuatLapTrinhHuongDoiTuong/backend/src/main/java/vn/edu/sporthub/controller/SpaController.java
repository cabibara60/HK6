package vn.edu.sporthub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Spring Boot phục vụ bản build React trong cùng ứng dụng khi đóng gói Docker. */
@Controller
public class SpaController {
    @GetMapping({
        "/",
        "/login",
        "/register",
        "/bookings",
        "/bookings/{id}",
        "/admin",
        "/admin/catalog",
        "/admin/closures"
    })
    public String frontend() {
        return "forward:/index.html";
    }
}
