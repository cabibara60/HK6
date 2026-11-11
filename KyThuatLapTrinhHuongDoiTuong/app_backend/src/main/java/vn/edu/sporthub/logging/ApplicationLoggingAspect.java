package vn.edu.sporthub.logging;

import java.util.Arrays;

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

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class ApplicationLoggingAspect {
    private static final String CONTROLLERS = "execution(* vn.edu.sporthub.controller..*(..))";
    private final ControllerLogData data;

    @Before(CONTROLLERS)
    void request(JoinPoint point) {
        if (!log.isInfoEnabled()) return;
        var method = ((MethodSignature) point.getSignature()).getMethod();
        log.info("Request {} {}\nargs:\n{}", route(), point.getSignature().toShortString(),
                data.request(method, point.getArgs()));
    }

    @AfterReturning(pointcut = CONTROLLERS + " || within(vn.edu.sporthub.exception.ApiExceptionHandler)",
            returning = "result")
    void response(JoinPoint point, Object result) {
        if (!log.isInfoEnabled()) return;
        int status = result instanceof ResponseEntity<?> entity ? entity.getStatusCode().value() : 200;
        log.info("Response {} {} status={}\nbody:\n{}", route(), point.getSignature().toShortString(),
                status, data.response(result));
    }

    @AfterThrowing(pointcut = CONTROLLERS + " || execution(* vn.edu.sporthub.service..*(..))"
            + " || this(vn.edu.sporthub.repository.*)", throwing = "failure")
    void failure(JoinPoint point, Throwable failure) {
        var level = failure instanceof ApiException api && api.getStatus().is4xxClientError()
                ? log.atWarn() : log.atError();
        var origin = Arrays.stream(failure.getStackTrace())
                .filter(frame -> frame.getClassName().startsWith("vn.edu.sporthub."))
                .findFirst().orElse(null);
        // SQL and integration exception messages can contain credentials or payment data.
        level.log("Failure {} {} exception={} origin={}", route(), point.getSignature().toShortString(),
                failure.getClass().getSimpleName(), origin);
    }

    private String route() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            var request = attributes.getRequest();
            return request.getMethod() + " " + request.getRequestURI();
        }
        return "(no HTTP request)";
    }
}
