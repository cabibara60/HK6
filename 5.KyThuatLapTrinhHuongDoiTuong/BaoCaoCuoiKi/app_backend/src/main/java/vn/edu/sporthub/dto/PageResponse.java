package vn.edu.sporthub.dto;

import org.springframework.data.domain.Page;

import java.util.List;

// DTO bọc dữ liệu danh sách có phân trang.
public record PageResponse<T>(
        List<T> content, int page, int size, long totalElements, int totalPages) {
    // Chuyển đổi từ Page của Spring Data sang PageResponse.
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
