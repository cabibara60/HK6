package vn.edu.sporthub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

// Điểm khởi chạy chính của ứng dụng Spring Boot SportHub.
@SpringBootApplication
public class SportHubApplication {
    // Khởi chạy ứng dụng web Spring Boot.
    public static void main(String[] args) {
        SpringApplication.run(SportHubApplication.class, args);
    }

    // Cung cấp đồng hồ UTC dùng chung qua DI.
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
