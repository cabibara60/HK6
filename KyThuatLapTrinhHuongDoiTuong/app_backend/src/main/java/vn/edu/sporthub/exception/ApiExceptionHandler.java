package vn.edu.sporthub.exception;

import vn.edu.sporthub.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;

import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.UUID;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ApiException.class)
    ResponseEntity<ApiError> business(ApiException e) {
        return ResponseEntity.status(e.getStatus()).body(ApiError.of(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validation(MethodArgumentNotValidException e) {
        var fields = new LinkedHashMap<String, String>();
        e.getBindingResult()
                .getFieldErrors()
                .forEach(f -> fields.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest()
                .body(
                        new ApiError(
                                "INVALID_REQUEST",
                                "Vui lòng kiểm tra thông tin.",
                                fields,
                                UUID.randomUUID().toString()));
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    ResponseEntity<ApiError> malformed(Exception e) {
        return ResponseEntity.badRequest()
                .body(ApiError.of("INVALID_REQUEST", "Dữ liệu hoặc định dạng không hợp lệ."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiError> integrity(DataIntegrityViolationException e) {
        return ResponseEntity.status(409)
                .body(ApiError.of("DATA_CONFLICT", "Dữ liệu đã tồn tại hoặc đang được sử dụng."));
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    ResponseEntity<ApiError> lock(PessimisticLockingFailureException e) {
        return ResponseEntity.status(503)
                .body(ApiError.of("RETRY_LATER", "Hệ thống đang bận. Vui lòng thử lại."));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ApiError> missingResource(NoResourceFoundException e, HttpServletRequest request) {
        var error = ApiError.of("NOT_FOUND", "Không tìm thấy tài nguyên.");
        log.info("Request {} {} {} -> 404", error.requestId(), e.getHttpMethod(), request.getRequestURI());
        return ResponseEntity.status(404).body(error);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> unexpected(Exception e) {
        var error = ApiError.of("INTERNAL_ERROR", "Không thể xử lý yêu cầu lúc này.");
        log.error("Request {} failed: {}", error.requestId(), e.getClass().getSimpleName());
        return ResponseEntity.internalServerError().body(error);
    }
}
