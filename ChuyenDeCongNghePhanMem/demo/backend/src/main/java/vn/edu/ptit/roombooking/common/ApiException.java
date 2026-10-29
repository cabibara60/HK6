package vn.edu.ptit.roombooking.common;

import java.util.List;

public class ApiException extends RuntimeException {
    private final int status;
    private final String code;
    private final List<ApiError.FieldError> fieldErrors;

    public ApiException(int status, String code, String message) {
        this(status, code, message, List.of());
    }

    private ApiException(int status, String code, String message, List<ApiError.FieldError> errors) {
        super(message);
        this.status = status;
        this.code = code;
        this.fieldErrors = errors;
    }

    public static ApiException field(String field, String message) {
        return new ApiException(400, "VALIDATION_ERROR", message,
                List.of(new ApiError.FieldError(field, message)));
    }

    public int getStatus() { return status; }
    public String getCode() { return code; }
    public List<ApiError.FieldError> getFieldErrors() { return fieldErrors; }
}
