package org.duckdns.ibooku.client;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** 도서 API나 메일 서버처럼 외부 시스템 호출에 실패했을 때 발생한다. 클라이언트에는 502로 응답한다. */
@ResponseStatus(HttpStatus.BAD_GATEWAY)
public class ExternalApiException extends RuntimeException {
    public ExternalApiException(String message, Throwable cause) {
        super(message, cause);
    }

    public ExternalApiException(String message) {
        super(message);
    }

    /** 인증키를 설정하지 않은 API는 호출하지 않고 실패로 처리한다. */
    static void requireKey(String name, String key) {
        if (key == null || key.isBlank()) {
            throw new ExternalApiException(name + " 환경변수가 없습니다.");
        }
    }
}
