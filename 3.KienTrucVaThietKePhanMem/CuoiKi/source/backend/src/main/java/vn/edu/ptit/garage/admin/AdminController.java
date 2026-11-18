package vn.edu.ptit.garage.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.ptit.garage.auth.AuthRepository;
import vn.edu.ptit.garage.auth.GaragePrincipal;
import vn.edu.ptit.garage.auth.User;

@RestController @RequestMapping("/api/v1/admin")
public class AdminController {
    private final AdminService admin;private final AuthRepository users;
    public AdminController(AdminService admin,AuthRepository users) { this.admin=admin;this.users=users; }
    public record UserInput(@NotBlank String role,boolean active) {}
    @GetMapping("/users") List<User> users() { return users.all(); }
    @PatchMapping("/users/{id}") User update(@AuthenticationPrincipal GaragePrincipal p,@PathVariable long id,@Valid @RequestBody UserInput input) { return admin.updateUser(p.user(),id,input.role(),input.active()); }
    @GetMapping("/summary") List<Map<String,Object>> summary(@RequestParam LocalDate from,@RequestParam LocalDate to) { return admin.summary(from,to); }
}
