package vn.edu.sporthub.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Repository: Spring Data JPA cung cấp phần truy cập dữ liệu.
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
