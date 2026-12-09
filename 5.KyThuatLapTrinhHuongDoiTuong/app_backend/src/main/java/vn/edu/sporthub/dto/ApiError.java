package vn.edu.sporthub.dto;

import java.util.Map;
import java.util.UUID;

// DTO trả về thông tin lỗi chuẩn cho client.
public record ApiError(
        String code, String message, Map<String, String> fieldErrors, String requestId) {
    // Tạo ApiError không có lỗi chi tiết từng trường.
    public static ApiError of(String code, String message) {
        return new ApiError(code, message, Map.of(), UUID.randomUUID().toString());
    }
}
