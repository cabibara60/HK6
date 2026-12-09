package vn.edu.sporthub.dto.response;

// DTO trả về tên header và token CSRF.
public record CsrfTokenResponse(String headerName, String token) {}
