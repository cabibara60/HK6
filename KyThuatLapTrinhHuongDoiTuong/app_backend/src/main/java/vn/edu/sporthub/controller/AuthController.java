package vn.edu.sporthub.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import vn.edu.sporthub.dto.request.ForgotPasswordRequest;
import vn.edu.sporthub.dto.request.ChangePasswordRequest;
import vn.edu.sporthub.dto.request.LoginRequest;
import vn.edu.sporthub.dto.request.RegisterRequest;
import vn.edu.sporthub.dto.response.CsrfTokenResponse;
import vn.edu.sporthub.exception.ApiException;
import vn.edu.sporthub.security.AccountPrincipal;
import vn.edu.sporthub.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService service;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository contexts;
    private final HttpSessionCsrfTokenRepository tokens;
    private final SessionRegistry sessions;

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        service.forgotPassword(request.email());
    }

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal AccountPrincipal actor,
                               @Valid @RequestBody ChangePasswordRequest body, HttpServletRequest request) {
        service.changePassword(actor.id(), body.currentPassword(), body.password());
        var session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
    }

    @GetMapping("/csrf")
    CsrfTokenResponse csrf(CsrfToken token) {
        return new CsrfTokenResponse(token.getHeaderName(), token.getToken());
    }

    @PostMapping("/register")
    ResponseEntity<AccountPrincipal.UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(201)
                .body(service.register(request.fullName(), request.email(), request.password()));
    }

    @PostMapping("/login")
    AccountPrincipal.UserResponse login(@Valid @RequestBody LoginRequest data,
                                        HttpServletRequest request,
                                        HttpServletResponse response) {
        try {
            var auth = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            data.email(), data.password()));
            new ChangeSessionIdAuthenticationStrategy().onAuthentication(auth, request, response);
            new CsrfAuthenticationStrategy(tokens).onAuthentication(auth, request, response);
            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
            contexts.saveContext(context, request, response);
            sessions.registerNewSession(request.getSession().getId(), auth.getPrincipal());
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
