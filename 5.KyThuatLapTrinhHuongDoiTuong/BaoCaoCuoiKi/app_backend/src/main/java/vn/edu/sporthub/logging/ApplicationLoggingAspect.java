package vn.edu.sporthub.logging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vn.edu.sporthub.exception.ApiException;

// Aspect ghi nhật ký request, response và ngoại lệ cho ứng dụng.
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class ApplicationLoggingAspect {
    private static final String CONTROLLERS = "execution(* vn.edu.sporthub.controller..*(..))";
    private final ControllerLogData data;

    // Ghi log request trước khi chạy vào Controller.
    @Before(CONTROLLERS)
    void request(JoinPoint point) {
        if (!log.isInfoEnabled()) return;
        var method = ((MethodSignature) point.getSignature()).getMethod();
        log.info("Request {} {}\nargs:\n{}", route(), point.getSignature().toShortString(),
                data.request(method, point.getArgs()));
    }

    // Ghi log kết quả trả về của Controller hoặc ExceptionHandler.
    @AfterReturning(pointcut = CONTROLLERS + " || within(vn.edu.sporthub.exception.ApiExceptionHandler)",
            returning = "result")
    void response(JoinPoint point, Object result) {
        if (!log.isInfoEnabled()) return;
        int status = result instanceof ResponseEntity<?> entity ? entity.getStatusCode().value() : 200;
        log.info("Response {} {} status={}\nbody:\n{}", route(), point.getSignature().toShortString(),
                status, data.response(result));
    }

    // Ghi log ngoại lệ phát sinh ở Controller, Service hoặc Repository.
    @AfterThrowing(pointcut = CONTROLLERS + " || execution(* vn.edu.sporthub.service..*(..))"
            + " || this(vn.edu.sporthub.repository.*)", throwing = "failure")
    void failure(JoinPoint point, Throwable failure) {
        var level = failure instanceof ApiException api && api.getStatus().is4xxClientError()
                ? log.atWarn() : log.atError();
        level.setCause(failure).log("Failure {} {}", route(), point.getSignature().toShortString());
    }

    // Lấy phương thức HTTP và đường dẫn của request hiện tại.
    private String route() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            var request = attributes.getRequest();
            return request.getMethod() + " " + request.getRequestURI();
        }
        return "(no HTTP request)";
    }
}
