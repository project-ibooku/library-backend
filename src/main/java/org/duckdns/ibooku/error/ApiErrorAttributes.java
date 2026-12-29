package org.duckdns.ibooku.error;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

/** Spring Boot의 기본 오류 본문(timestamp, status, error, path)에 code와 message를 더한다. */
@Component
public class ApiErrorAttributes extends DefaultErrorAttributes {
    @Override
    public Map<String, Object> getErrorAttributes(WebRequest request, ErrorAttributeOptions options) {
        Map<String, Object> attributes = super.getErrorAttributes(request, options);
        ErrorCode errorCode = getError(request) instanceof ApiException exception
                ? exception.getErrorCode()
                : ErrorCode.of((int) attributes.get("status"));

        attributes.put("code", errorCode.name());
        attributes.put("message", errorCode.getMessage()); // 예외 메시지에는 입력값이 들어갈 수 있어 쓰지 않는다.
        return attributes;
    }
}
