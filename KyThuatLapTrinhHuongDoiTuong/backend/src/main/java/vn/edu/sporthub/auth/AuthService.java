package vn.edu.sporthub.auth;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.edu.sporthub.common.ApiException;
import vn.edu.sporthub.user.*;

import java.time.Clock;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder
            encoder;
    private final Clock clock;

    @Transactional
    public AccountPrincipal.UserResponse register(String name, String email, String password) {
        if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
            throw ApiException.badRequest("Mật khẩu tối đa 72 byte UTF-8.");
        email = email.trim().toLowerCase(Locale.ROOT);
        if (users.findByEmail(email).isPresent())
            throw ApiException.conflict("EMAIL_EXISTS", "Email đã được sử dụng.");
        var user =
                users.save(
                        new User(
                                name.trim(),
                                email,
                                encoder.encode(password),
                                Role.CUSTOMER,
                                clock.instant()));
        return AccountPrincipal.from(user).response();
    }
}
