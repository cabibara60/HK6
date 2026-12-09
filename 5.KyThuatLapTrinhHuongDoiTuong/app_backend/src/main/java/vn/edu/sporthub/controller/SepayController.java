package vn.edu.sporthub.controller;

import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.sporthub.security.AccountPrincipal;
import vn.edu.sporthub.service.SepayService;

// Controller tạo mã QR SePay và nhận webhook IPN từ bên ngoài.
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SepayController {
    private final SepayService service;

    // Kiểm tra trạng thái bật/tắt cấu hình SePay.
    @GetMapping("/sepay/enabled")
    public boolean enabled() {
        return service.enabled();
    }

    // Tạo hóa đơn và ảnh QR thanh toán SePay cho đơn đặt.
    @PostMapping("/bookings/{id}/sepay")
    public SepayService.Checkout checkout(@AuthenticationPrincipal AccountPrincipal actor,
                                          @PathVariable Long id) {
        return service.checkout(actor, id);
    }

    // Tiếp nhận webhook/IPN xác nhận thanh toán từ máy chủ SePay.
    @PostMapping("/sepay/ipn")
    public Map<String, Boolean> ipn(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "X-Secret-Key", required = false) String secretKey,
            @RequestBody JsonNode data) {
        boolean processed = service.receive(authorization, secretKey, data);
        return Map.of("success", true, "processed", processed);
    }
}
