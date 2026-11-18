package vn.edu.ptit.garage.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthenticationManager authentication;
    private final AuthRepository users;
    private final PasswordEncoder encoder;
    private final HttpSessionSecurityContextRepository contexts;
    private final HttpSessionCsrfTokenRepository csrf;
    public AuthController(AuthenticationManager authentication,AuthRepository users,PasswordEncoder encoder,HttpSessionSecurityContextRepository contexts,HttpSessionCsrfTokenRepository csrf) {
        this.authentication=authentication;this.users=users;this.encoder=encoder;this.contexts=contexts;this.csrf=csrf;
    }
    public record Login(@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(max=72) String password) {}
    public record Registration(@NotBlank @Size(max=120) String fullName,@NotBlank @Email @Size(max=254) String email,
        @NotBlank @Size(max=20) String phone,@NotBlank @Size(min=10,max=72) String password) {}
    @GetMapping("/csrf") Map<String,String> csrf(CsrfToken token) { return Map.of("token",token.getToken(),"headerName",token.getHeaderName()); }
    @GetMapping("/me") User me(@AuthenticationPrincipal GaragePrincipal principal) { return principal.user(); }
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    User register(@Valid @RequestBody Registration dto) { return users.create(dto.fullName(),dto.email(),dto.phone(),encoder.encode(dto.password()),"CUSTOMER"); }
    @PostMapping("/login") User login(@Valid @RequestBody Login dto,HttpServletRequest request,HttpServletResponse response) {
        var authenticated=authentication.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(dto.email(),dto.password()));
        request.getSession();request.changeSessionId();
        var context=SecurityContextHolder.createEmptyContext();context.setAuthentication(authenticated);
        SecurityContextHolder.setContext(context);contexts.saveContext(context,request,response);
        csrf.saveToken(null,request,response);
        return ((GaragePrincipal)authenticated.getPrincipal()).user();
    }
}
