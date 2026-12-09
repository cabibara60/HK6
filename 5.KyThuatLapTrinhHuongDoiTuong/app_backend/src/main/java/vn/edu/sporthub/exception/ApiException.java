package vn.edu.sporthub.exception;

import lombok.Getter;

import org.springframework.http.HttpStatus;

// Ngoại lệ nghiệp vụ chứa mã HTTP, mã lỗi và thông báo.
@Getter
public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    // Khởi tạo ngoại lệ nghiệp vụ.
    public ApiException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    // Tạo lỗi xung đột nghiệp vụ (409).
    public static ApiException conflict(String code, String message) {
        return new ApiException(HttpStatus.CONFLICT, code, message);
    }

    // Tạo lỗi dữ liệu đầu vào không hợp lệ (400).
    public static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", message);
    }

    // Tạo lỗi không tìm thấy dữ liệu (404).
    public static ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Không tìm thấy dữ liệu.");
    }
}
