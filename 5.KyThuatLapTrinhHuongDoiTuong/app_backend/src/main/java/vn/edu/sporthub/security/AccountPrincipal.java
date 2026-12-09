package vn.edu.sporthub.security;

import vn.edu.sporthub.entity.Role;
import vn.edu.sporthub.entity.User;

import org.springframework.security.core.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;


import java.util.Collection;
import java.util.List;

// Thông tin người dùng đã đăng nhập dùng cho Spring Security.
public record AccountPrincipal(
        Long id, String fullName, String email, String passwordHash, Role role, boolean active)
        implements UserDetails {
    // Tạo AccountPrincipal từ thực thể User.
    public static AccountPrincipal from(User u) {
        return new AccountPrincipal(
                u.getId(),
                u.getFullName(),
                u.getEmail(),
                u.getPasswordHash(),
                u.getRole(),
                u.isActive());
    }

    // Kiểm tra tài khoản có quyền ADMIN hay không.
    public boolean admin() {
        return role == Role.ADMIN;
    }

    public String getUsername() {
        return email;
    }

    public String getPassword() {
        return passwordHash;
    }

    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    public boolean isEnabled() {
        return active;
    }

    // Chuyển sang DTO phản hồi không chứa passwordHash.
    public UserResponse response() {
        return new UserResponse(id, fullName, email, role);
    }

    // DTO thông tin người dùng trả về client.
    public record UserResponse(Long id, String fullName, String email, Role role) {}
}
