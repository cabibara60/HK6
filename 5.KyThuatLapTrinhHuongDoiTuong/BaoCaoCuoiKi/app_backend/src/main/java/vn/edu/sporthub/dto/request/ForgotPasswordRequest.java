package vn.edu.sporthub.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO yêu cầu gửi lại mật khẩu qua email.
public record ForgotPasswordRequest(@NotBlank @Email @Size(max = 254) String email) {}
