package vn.edu.sporthub.dto.request;

import jakarta.validation.constraints.NotBlank;

// DTO yêu cầu đăng nhập.
public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
