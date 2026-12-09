package vn.edu.sporthub.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;

import lombok.*;

import java.time.Instant;

// Thực thể tài khoản người dùng.
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private Instant createdAt;

    // Cập nhật mật khẩu đã mã hóa mới.
    public void changePassword(String encodedPassword) {
        passwordHash = encodedPassword;
    }

    // Tạo tài khoản người dùng mới.
    public User(String fullName, String email, String passwordHash, Role role, Instant now) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = true;
        this.createdAt = now;
    }
    @AssertTrue(message = "Invalid User business values")
    private boolean isBusinessValid() {
        return email != null && email.equals(email.trim().toLowerCase(java.util.Locale.ROOT)) && role != null;
    }
}
