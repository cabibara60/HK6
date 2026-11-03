package vn.edu.sporthub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

@SpringBootApplication
public class SportHubApplication {
    public static void main(String[] args) {
        SpringApplication.run(SportHubApplication.class, args);
    }

    // DI: thời gian là dependency, không gọi Instant.now() rải rác trong nghiệp vụ.
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
