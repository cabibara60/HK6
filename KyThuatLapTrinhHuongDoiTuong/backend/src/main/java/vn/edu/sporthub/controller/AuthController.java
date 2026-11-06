package vn.edu.sporthub.controller;

import vn.edu.sporthub.security.AccountPrincipal;
import vn.edu.sporthub.service.AuthService;

import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.*;
import org.springframework.web.bind.annotation.*;

import vn.edu.sporthub.exception.ApiException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService service;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository contexts;
    private final HttpSessionCsrfTokenRepository tokens;

    record Register(
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 8, max = 72) String password) {}

    record Login(@NotBlank String email, @NotBlank String password) {}

    record Token(String headerName, String token) {}

    @GetMapping("/csrf")
    Token csrf(CsrfToken token) {
        return new Token(token.getHeaderName(), token.getToken());
    }

    @PostMapping("/register")
    ResponseEntity<AccountPrincipal.UserResponse> register(@Valid @RequestBody Register r) {
        return ResponseEntity.status(201)
                .body(service.register(r.fullName(), r.email(), r.password()));
    }

    @PostMapping("/login")
    AccountPrincipal.UserResponse login(
            @Valid @RequestBody Login data,
            HttpServletRequest request,
            HttpServletResponse response) {
        try {
            var auth =
                    authenticationManager.authenticate(
                            UsernamePasswordAuthenticationToken.unauthenticated(
                                    data.email(), data.password()));
            new ChangeSessionIdAuthenticationStrategy().onAuthentication(auth, request, response);
            new CsrfAuthenticationStrategy(tokens).onAuthentication(auth, request, response);
            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
            contexts.saveContext(context, request, response);
            return ((AccountPrincipal) auth.getPrincipal()).response();
        } catch (AuthenticationException e) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "INVALID_CREDENTIALS",
                    "Email hoặc mật khẩu không đúng.");
        }
    }

    @GetMapping("/me")
    AccountPrincipal.UserResponse me(@AuthenticationPrincipal AccountPrincipal user) {
        return user.response();
    }
}
