package vn.ptit.movie.web;

import java.util.*;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import vn.ptit.movie.dto.ErrorDto;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(ApiException.class)
  public ResponseEntity<ErrorDto> api(ApiException e) {
    return response(e.getStatus(), e.getMessage(), Map.of());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorDto> invalid(MethodArgumentNotValidException e) {
    Map<String, String> fields = new LinkedHashMap<>();
    e.getBindingResult()
        .getFieldErrors()
        .forEach(f -> fields.put(f.getField(), f.getDefaultMessage()));
    return response(400, "Dữ liệu gửi lên không hợp lệ.", fields);
  }

  @ExceptionHandler({
    MethodArgumentTypeMismatchException.class,
    HttpMessageNotReadableException.class
  })
  public ResponseEntity<ErrorDto> malformed(Exception e) {
    return response(400, "Sai định dạng dữ liệu.", Map.of());
  }

  @ExceptionHandler(OptimisticLockingFailureException.class)
  public ResponseEntity<ErrorDto> conflict(Exception e) {
    return response(409, "Phiên đang được cập nhật. Hãy đồng bộ lại.", Map.of());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorDto> unexpected(Exception e) {
    String id = UUID.randomUUID().toString();
    org.slf4j.LoggerFactory.getLogger(getClass()).error("Request failed: {}", id, e);
    return ResponseEntity.internalServerError()
        .body(new ErrorDto("HTTP_500", "Không thể xử lý yêu cầu lúc này.", Map.of(), id));
  }

  private ResponseEntity<ErrorDto> response(
      int status, String message, Map<String, String> fields) {
    return ResponseEntity.status(status)
        .body(new ErrorDto("HTTP_" + status, message, fields, UUID.randomUUID().toString()));
  }
}
