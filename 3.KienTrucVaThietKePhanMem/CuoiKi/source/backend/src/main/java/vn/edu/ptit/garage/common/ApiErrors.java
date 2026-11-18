package vn.edu.ptit.garage.common;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiErrors {
    private static final Logger LOG = LoggerFactory.getLogger(ApiErrors.class);
    public record ErrorBody(String code, String message, Map<String,String> fieldErrors, String traceId) {}
    private ResponseEntity<ErrorBody> error(int status, String code, String message, Map<String,String> fields, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErrorBody(code, message, fields, String.valueOf(request.getAttribute("traceId"))));
    }
    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorBody> business(ApiException ex, HttpServletRequest request) {
        return error(ex.status(), ex.code(), ex.getMessage(), Map.of(), request);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorBody> validation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        var fields = ex.getBindingResult().getFieldErrors().stream().collect(Collectors.toMap(
                e -> e.getField(), e -> e.getDefaultMessage() == null ? "Không hợp lệ" : e.getDefaultMessage(), (a,b) -> a));
        return error(400, "VALIDATION_ERROR", "Vui lòng kiểm tra các trường đã nhập.", fields, request);
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErrorBody> malformed(Exception ex, HttpServletRequest request) {
        return error(400,"VALIDATION_ERROR","Dữ liệu yêu cầu không hợp lệ.",Map.of(),request);
    }
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ErrorBody> authentication(AuthenticationException ex, HttpServletRequest request) {
        return error(401,"UNAUTHENTICATED","Email hoặc mật khẩu không đúng.",Map.of(),request);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorBody> conflict(DataIntegrityViolationException ex, HttpServletRequest request) {
        return error(409,"DATA_CONFLICT","Dữ liệu đã tồn tại hoặc tài nguyên vừa được người khác sử dụng.",Map.of(),request);
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorBody> unexpected(Exception ex, HttpServletRequest request) {
        LOG.error("Unhandled error traceId={} type={}",request.getAttribute("traceId"),ex.getClass().getSimpleName());
        return error(500,"INTERNAL_ERROR","Không thể xử lý yêu cầu. Vui lòng thử lại.",Map.of(),request);
    }
}
