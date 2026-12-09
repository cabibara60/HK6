package vn.edu.sporthub.service;

import org.springframework.security.core.session.SessionInformation;
import vn.edu.sporthub.entity.Role;
import vn.edu.sporthub.entity.User;
import vn.edu.sporthub.repository.UserRepository;
import vn.edu.sporthub.security.AccountPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.sporthub.exception.ApiException;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;

// Service xử lý đăng ký, đổi mật khẩu và quên mật khẩu qua email.
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final Clock clock;
    private final JavaMailSender mail;
    private final ThreadPoolTaskExecutor passwordResetExecutor;
    private final SessionRegistry sessions;
    private final PlatformTransactionManager transactions;
    private final SecureRandom random = new SecureRandom();
    private final Map<Long, Instant> lastRecovery = Collections.synchronizedMap(new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Instant> eldest) {
            return size() > 1024;
        }
    });

    @Value("${spring.mail.username:}")
    private String mailFrom;

    @Value("${sepay.public-base-url:http://localhost:8088}")
    private String publicBaseUrl;

    // Đưa yêu cầu quên mật khẩu vào hàng đợi chạy nền.
    public void forgotPassword(String email) {
        var normalized = email.trim().toLowerCase(Locale.ROOT);
        try {
            passwordResetExecutor.execute(() -> sendGeneratedPassword(normalized));
        } catch (TaskRejectedException e) {
            log.warn("Password recovery mail queue is full");
        }
    }

    // Tạo mật khẩu ngẫu nhiên, cập nhật DB và gửi qua Gmail SMTP.
    private void sendGeneratedPassword(String email) {
        try {
            var transaction = new TransactionTemplate(transactions);
            transaction.setTimeout(20);
            var userId = transaction.execute(status -> {
                var user = users.lockByEmail(email).orElse(null);
                if (user == null || !user.isActive()) return null;
                var previous = lastRecovery.get(user.getId());
                if (previous != null && clock.instant().isBefore(previous.plusSeconds(60))) return null;
                var bytes = new byte[18];
                random.nextBytes(bytes);
                var password = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                var message = new SimpleMailMessage();
                if (!mailFrom.isBlank()) message.setFrom(mailFrom);
                message.setTo(user.getEmail());
                message.setSubject("SportHub - Mật khẩu mới của bạn");
                message.setText("Mật khẩu mới do hệ thống tạo: " + password
                        + "\n\nHãy đăng nhập bằng email của bạn và mật khẩu trên."
                        + "\nSau khi đăng nhập, vui lòng vào mục Đổi mật khẩu để đặt mật khẩu riêng."
                        + "\n" + publicBaseUrl.replaceAll("/+$", "") + "/change-password");
                user.changePassword(encoder.encode(password));
                users.flush();
                // SMTP errors roll back the password change. Do not log the mail body or exception message.
                mail.send(message);
                lastRecovery.put(user.getId(), clock.instant());
                return user.getId();
            });
            if (userId != null) expireSessions(userId);
        } catch (RuntimeException e) {
            log.warn("Password recovery failed: {}", e.getClass().getSimpleName());
        }
    }

    // Đổi mật khẩu cho người dùng hiện tại và hủy các phiên cũ.
    public void changePassword(Long userId, String currentPassword, String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72
                || currentPassword.getBytes(StandardCharsets.UTF_8).length > 72)
            throw ApiException.badRequest("Mật khẩu tối đa 72 byte UTF-8.");
        new TransactionTemplate(transactions).executeWithoutResult(status -> {
            var user = users.lockById(userId).filter(User::isActive).orElseThrow(ApiException::notFound);
            if (!encoder.matches(currentPassword, user.getPasswordHash()))
                throw ApiException.badRequest("Mật khẩu hiện tại không đúng.");
            if (encoder.matches(password, user.getPasswordHash()))
                throw ApiException.badRequest("Mật khẩu mới phải khác mật khẩu hiện tại.");
            user.changePassword(encoder.encode(password));
        });
        expireSessions(userId);
    }

    // Đánh dấu hết hạn toàn bộ phiên đăng nhập của userId.
    private void expireSessions(Long userId) {
        for (var principal : sessions.getAllPrincipals()) {
            if (principal instanceof AccountPrincipal account && account.id().equals(userId))
                sessions.getAllSessions(principal, false).forEach(SessionInformation::expireNow);
        }
    }

    // Đăng ký tài khoản khách hàng mới.
    @Transactional
    public AccountPrincipal.UserResponse register(String name, String email, String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72)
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
