package vn.edu.sporthub.config;

import vn.edu.sporthub.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.context.*;
import org.springframework.security.web.csrf.*;
import vn.edu.sporthub.security.AccountPrincipal;
import vn.edu.sporthub.dto.ApiError;

import java.math.BigDecimal;
import java.util.Locale;

// Cấu hình bảo mật Spring Security, phiên đăng nhập và định dạng JSON.
@Configuration
public class SecurityConfig {
    // Mã hóa mật khẩu bằng BCrypt.
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Tìm thông tin người dùng theo email đã chuẩn hóa chữ thường.
    @Bean
    UserDetailsService userDetailsService(UserRepository users) {
        return email -> users.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .map(AccountPrincipal::from)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
    }

    // Khởi tạo bộ xác thực tài khoản dùng BCrypt.
    @Bean
    AuthenticationManager authenticationManager(UserDetailsService users, PasswordEncoder encoder) {
        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    // Lưu trạng thái đăng nhập trong HTTP Session.
    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // Lưu và cấp mã chống giả mạo CSRF trong session.
    @Bean
    HttpSessionCsrfTokenRepository csrfRepository() {
        return new HttpSessionCsrfTokenRepository();
    }

    // Chuyển Long và BigDecimal sang chuỗi JSON để tránh sai số phía client.
    @Bean
    Jackson2ObjectMapperBuilderCustomizer jsonTypes() {
        return builder ->
                builder.serializerByType(Long.class, ToStringSerializer.instance)
                        .serializerByType(BigDecimal.class, ToStringSerializer.instance);
    }

    // Cấu hình phân quyền endpoint, CSRF, session hết hạn và lỗi 401/403.
    @Bean
    SecurityFilterChain security(
            HttpSecurity http,
            ObjectMapper mapper,
            SecurityContextRepository contexts,
            HttpSessionCsrfTokenRepository csrf,
            org.springframework.security.core.session.SessionRegistry sessions)
            throws Exception {
        return http.csrf(c -> c.csrfTokenRepository(csrf).ignoringRequestMatchers("/api/sepay/ipn"))
                .securityContext(c -> c.securityContextRepository(contexts))
                .sessionManagement(s -> s.maximumSessions(-1).sessionRegistry(sessions)
                        .expiredSessionStrategy(event -> {
                            var response = event.getResponse();
                            response.setStatus(401);
                            response.setContentType("application/json;charset=UTF-8");
                            mapper.writeValue(response.getOutputStream(),
                                    ApiError.of("SESSION_EXPIRED", "Phiên đăng nhập đã hết hiệu lực. Vui lòng đăng nhập lại."));
                        }))
                .authorizeHttpRequests(
                        a ->
                                a.requestMatchers(
                                                "/api/auth/csrf",
                                                "/api/auth/register",
                                                "/api/auth/login",
                                                "/api/auth/forgot-password",
                                                "/error")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/api/courts/**",
                                                "/api/rentals/slots",
                                                "/api/equipment-types")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/api/sepay/ipn").permitAll()
                                        .requestMatchers("/api/admin/**")
                                        .hasRole("ADMIN")
                                        .requestMatchers(HttpMethod.POST, "/api/bookings", "/api/rentals")
                                        .hasRole("CUSTOMER")
                                        .requestMatchers(HttpMethod.GET, "/api/bookings/mine", "/api/rentals/mine")
                                        .hasRole("CUSTOMER")
                                        .requestMatchers("/api/**")
                                        .authenticated()
                                        .anyRequest()
                                        .permitAll())
                .exceptionHandling(
                        e -> e.authenticationEntryPoint(
                                        (req, res, ex) -> {
                                            res.setStatus(401);
                                            res.setContentType(
                                                    "application/json;charset=UTF-8");
                                            mapper.writeValue(
                                                    res.getOutputStream(),
                                                    ApiError.of(
                                                            "UNAUTHENTICATED",
                                                            "Vui lòng đăng nhập."));
                                        })
                                .accessDeniedHandler(
                                        (req, res, ex) -> {
                                            res.setStatus(403);
                                            res.setContentType(
                                                    "application/json;charset=UTF-8");
                                            mapper.writeValue(
                                                    res.getOutputStream(),
                                                    ApiError.of(
                                                            "FORBIDDEN",
                                                            "Bạn không có quyền hoặc phiên"
                                                                    + " bảo mật đã hết hạn."));
                                        }))
                .logout(
                        l ->
                                l.logoutUrl("/api/auth/logout")
                                        .logoutSuccessHandler((req, res, a) -> res.setStatus(204)))
                .build();
    }
}
