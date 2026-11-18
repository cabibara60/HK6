package vn.edu.ptit.garage;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GarageApplication {
    public static void main(String[] args) { SpringApplication.run(GarageApplication.class, args); }
    @Bean Clock clock() { return Clock.systemUTC(); }
}
