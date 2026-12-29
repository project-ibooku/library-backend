package org.duckdns.ibooku.error;

import lombok.Getter;
import org.springframework.web.server.ResponseStatusException;

/** 정해진 code로 응답하는 오류 */
@Getter
public class ApiException extends ResponseStatusException {
    private final ErrorCode errorCode;

    public ApiException(ErrorCode errorCode) {
        super(errorCode.getStatus(), errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
