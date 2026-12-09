package vn.edu.sporthub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.session.HttpSessionEventPublisher;

// Cấu hình luồng gửi email nền và theo dõi phiên đăng nhập.
@Configuration
public class PasswordResetConfig {

    // Tạo ThreadPool chạy tác vụ gửi email quên mật khẩu.
    @Bean
    ThreadPoolTaskExecutor passwordResetExecutor() {
        var executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(32);
        executor.setThreadNamePrefix("password-reset-");
        return executor;
    }

    // Lưu danh sách phiên đăng nhập đang hoạt động.
    @Bean
    SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    // Đồng bộ sự kiện hủy HTTP Session với Spring Security.
    @Bean
    HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }
}
