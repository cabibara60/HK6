package vn.edu.ptit.garage.vehicle;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.ptit.garage.auth.GaragePrincipal;

@RestController @RequestMapping("/api/v1")
public class VehicleController {
    private final VehicleRepository vehicles;
    public VehicleController(VehicleRepository vehicles) { this.vehicles=vehicles; }
    public record VehicleInput(@NotBlank @Pattern(regexp="[A-Za-z0-9 .-]{5,15}") String plate,
        @NotBlank @Size(max=60) String brand,@NotBlank @Size(max=60) String model,@Min(1950) @Max(2100) Integer manufactureYear) {}
    @GetMapping("/vehicles") List<Vehicle> list(@AuthenticationPrincipal GaragePrincipal p) { return vehicles.list(p.user().id()); }
    @GetMapping("/staff/customers/{id}/vehicles") List<Vehicle> customerVehicles(@PathVariable long id) { return vehicles.list(id); }
    @PostMapping("/vehicles") @ResponseStatus(HttpStatus.CREATED)
    Vehicle create(@AuthenticationPrincipal GaragePrincipal p,@Valid @RequestBody VehicleInput dto) { return vehicles.save(null,p.user().id(),dto); }
    @PatchMapping("/vehicles/{id}") Vehicle update(@AuthenticationPrincipal GaragePrincipal p,@PathVariable long id,@Valid @RequestBody VehicleInput dto) { return vehicles.save(id,p.user().id(),dto); }
}
