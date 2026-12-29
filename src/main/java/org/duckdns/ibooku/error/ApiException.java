package org.duckdns.ibooku.error;

import lombok.Getter;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** 정해진 code로 응답하는 오류 */
@Getter
public class ApiException extends ResponseStatusException {
    private final ErrorCode errorCode;
    private final List<FieldError> errors;

    public ApiException(ErrorCode errorCode) {
        this(errorCode, List.of());
    }

    private ApiException(ErrorCode errorCode, List<FieldError> errors) {
        super(errorCode.getStatus(), errorCode.getMessage());
        this.errorCode = errorCode;
        this.errors = errors;
    }

    public static ApiException invalidInput(String field, String message) {
        return new ApiException(ErrorCode.INVALID_INPUT, List.of(new FieldError(field, message)));
    }
}
