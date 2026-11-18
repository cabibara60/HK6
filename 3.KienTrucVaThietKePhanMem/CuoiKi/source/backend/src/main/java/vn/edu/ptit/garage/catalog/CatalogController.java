package vn.edu.ptit.garage.catalog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.edu.ptit.garage.admin.AdminService;
import vn.edu.ptit.garage.auth.AuthRepository;
import vn.edu.ptit.garage.auth.User;

@RestController @RequestMapping("/api/v1")
public class CatalogController {
    private final CatalogRepository catalog;
    private final AuthRepository users;
    private final AdminService admin;
    public CatalogController(CatalogRepository catalog,AuthRepository users,AdminService admin) { this.catalog=catalog;this.users=users;this.admin=admin; }
    public record ServiceInput(@NotBlank @Size(max=120) String name,@NotNull @Size(max=1000) String description,
        @NotNull @DecimalMin("0") @DecimalMax("999999999999") BigDecimal price,@Min(30) @Max(240) int durationMinutes,boolean active) {}
    public record BayInput(@NotBlank @Size(max=80) String name,boolean active) {}
    @GetMapping("/services") List<ServiceItem> services() { return catalog.list(false); }
    @GetMapping("/admin/services") List<ServiceItem> allServices() { return catalog.list(true); }
    @PostMapping("/admin/services") @ResponseStatus(HttpStatus.CREATED)
    ServiceItem create(@Valid @RequestBody ServiceInput input) { return admin.saveService(null,input); }
    @PatchMapping("/admin/services/{id}") ServiceItem update(@PathVariable long id,@Valid @RequestBody ServiceInput input) { return admin.saveService(id,input); }
    @GetMapping("/admin/bays") List<CatalogRepository.Bay> bays() { return catalog.bays(true); }
    @PatchMapping("/admin/bays/{id}") void bay(@PathVariable long id,@Valid @RequestBody BayInput input) { admin.saveBay(id,input); }
    @GetMapping("/staff/technicians") List<User> technicians() { return users.byRole("TECHNICIAN"); }
    @GetMapping("/staff/customers") List<User> customers() { return users.byRole("CUSTOMER"); }
}
