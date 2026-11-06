package vn.edu.sporthub.config;

import vn.edu.sporthub.entity.Booking;
import vn.edu.sporthub.entity.Court;
import vn.edu.sporthub.entity.EquipmentType;
import vn.edu.sporthub.entity.PaymentRecord;
import vn.edu.sporthub.entity.Role;
import vn.edu.sporthub.entity.User;
import vn.edu.sporthub.repository.BookingRepository;
import vn.edu.sporthub.repository.CourtRepository;
import vn.edu.sporthub.repository.EquipmentRepository;
import vn.edu.sporthub.repository.PaymentRepository;
import vn.edu.sporthub.repository.UserRepository;
import vn.edu.sporthub.service.BookingPolicy;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "sporthub.demo.enabled", havingValue = "true")
public class DemoData implements ApplicationRunner {
    private final UserRepository users;
    private final CourtRepository courts;
    private final EquipmentRepository equipment;
    private final PasswordEncoder encoder;
    private final Clock clock;
    private final BookingRepository bookings;
    private final PaymentRepository payments;

    @Value("${sporthub.demo.admin-email}")
    private String adminEmail;

    @Value("${sporthub.demo.customer-email}")
    private String customerEmail;

    @Value("${sporthub.demo.password}")
    private String password;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (password.length() < 8 || password.length() > 72)
            throw new IllegalStateException("sporthub.demo.password must contain 8-72 characters");
        createUser(adminEmail, "Quản trị SportHub", Role.ADMIN);
        createUser(customerEmail, "Khách trải nghiệm", Role.CUSTOMER);
        if (courts.count() == 0)
            for (int i = 1; i <= 3; i++)
                courts.save(
                        new Court(
                                "Sân " + String.format("%02d", i),
                                null,
                                new BigDecimal("100000"),
                                clock.instant()));
        if (equipment.count() == 0)
            equipment.save(new EquipmentType("Vợt cầu lông", 10, new BigDecimal("20000")));
        if (bookings.count() == 0) createDemoBookings();
    }

    private void createDemoBookings() {
        var availableCourts = courts.findByActiveTrueOrderByIdAsc();
        var availableEquipment = equipment.findByActiveTrueOrderByIdAsc();
        if (availableCourts.size() < 3 || availableEquipment.isEmpty()) return;
        var type = availableEquipment.getFirst();
        if (type.getTotalQuantity() < 2) return;
        var customer =
                users.findByEmail(customerEmail.trim().toLowerCase(Locale.ROOT)).orElseThrow();
        var admin = users.findByEmail(adminEmail.trim().toLowerCase(Locale.ROOT)).orElseThrow();
        var today = LocalDate.now(clock.withZone(BookingPolicy.ZONE));
        var tomorrow = today.plusDays(1).atTime(18, 0).atZone(BookingPolicy.ZONE).toInstant();
        demoBooking(customer, availableCourts.getFirst(), type, tomorrow);
        var cancelled =
                demoBooking(customer, availableCourts.get(1), type, tomorrow.plusSeconds(3600));
        cancelled.cancel("Đơn minh họa đã hủy", clock.instant());
        var current = clock.instant().atZone(BookingPolicy.ZONE);
        var activeStart = current.withMinute(0).withSecond(0).withNano(0).toInstant();
        if (current.getHour() < 6 || current.getHour() >= 22)
            activeStart = today.minusDays(1).atTime(21, 0).atZone(BookingPolicy.ZONE).toInstant();
        var active = demoBooking(customer, availableCourts.get(2), type, activeStart);
        active.checkIn(activeStart);
        var past = today.minusDays(1).atTime(18, 0).atZone(BookingPolicy.ZONE).toInstant();
        var completed = demoBooking(customer, availableCourts.getFirst(), type, past);
        completed.checkIn(past);
        completed.returnEquipment();
        payments.save(new PaymentRecord(completed, admin.getId(), past.plusSeconds(600)));
        completed.complete(true, past.plusSeconds(3300));
    }

    private Booking demoBooking(
            User customer, Court court, EquipmentType equipment, Instant start) {
        return bookings.save(
                Booking.confirm(
                        customer.getId(),
                        court,
                        start,
                        UUID.randomUUID(),
                        "demo-seed",
                        Map.of(equipment, 2),
                        start.minusSeconds(86400)));
    }

    private void createUser(String email, String name, Role role) {
        var normalized = email.trim().toLowerCase(Locale.ROOT);
        if (users.findByEmail(normalized).isEmpty())
            users.save(new User(name, normalized, encoder.encode(password), role, clock.instant()));
    }
}
