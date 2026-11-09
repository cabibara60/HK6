package vn.edu.sporthub.controller;

import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.sporthub.security.AccountPrincipal;
import vn.edu.sporthub.service.SepayService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SepayController {
    private final SepayService service;

    @GetMapping("/sepay/enabled")
    public boolean enabled() { return service.enabled(); }

    @PostMapping("/bookings/{id}/sepay")
    public SepayService.Checkout checkout(@AuthenticationPrincipal AccountPrincipal actor, @PathVariable Long id) {
        return service.checkout(actor, id);
    }

    @PostMapping("/sepay/ipn")
    public Map<String,Boolean> ipn(@RequestHeader(value="X-Secret-Key", required=false) String key,
                                   @RequestBody JsonNode data) {
        service.receive(key, data);
        return Map.of("success", true);
    }
}
