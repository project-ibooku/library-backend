package org.duckdns.ibooku.error;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.webmvc.error.DefaultErrorAttributes;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.core.JacksonException;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Spring Boot의 기본 오류 본문(timestamp, status, error, path)에 code와 message를 더하고, 입력 오류면 errors도 더한다. */
@Component
public class ApiErrorAttributes extends DefaultErrorAttributes {
    private static final String REQUIRED = "필수 값입니다.";
    private static final String BAD_FORMAT = "형식이 올바르지 않습니다.";

    @Override
    public Map<String, Object> getErrorAttributes(WebRequest request, ErrorAttributeOptions options) {
        Map<String, Object> attributes = super.getErrorAttributes(request, options);
        Throwable error = getError(request);
        ErrorCode errorCode = error instanceof ApiException exception
                ? exception.getErrorCode()
                : ErrorCode.of((int) attributes.get("status"));

        attributes.put("code", errorCode.name());
        attributes.put("message", errorCode.getMessage()); // 예외 메시지에는 입력값이 들어갈 수 있어 쓰지 않는다.
        if (errorCode == ErrorCode.INVALID_INPUT) {
            attributes.put("errors", fieldErrors(error));
        } else {
            attributes.remove("errors");
        }
        return attributes;
    }

    private static List<FieldError> fieldErrors(Throwable error) {
        return switch (error) {
            case ApiException e -> e.getErrors();
            case BindingResult e -> fieldErrors((Errors) e).toList();
            case HandlerMethodValidationException e -> e.getParameterValidationResults().stream()
                    .flatMap(result -> result instanceof ParameterErrors errors
                            ? fieldErrors(errors)
                            : result.getResolvableErrors().stream()
                                    .map(message -> new FieldError(result.getMethodParameter().getParameterName(), message.getDefaultMessage())))
                    .toList();
            case MissingServletRequestParameterException e -> List.of(new FieldError(e.getParameterName(), REQUIRED));
            case MethodArgumentTypeMismatchException e -> List.of(new FieldError(e.getName(), BAD_FORMAT));
            case HttpMessageNotReadableException e -> List.of(new FieldError(jsonPath(e.getCause()), BAD_FORMAT));
            case null, default -> List.of();
        };
    }

    private static Stream<FieldError> fieldErrors(Errors errors) {
        return errors.getFieldErrors().stream()
                // 형식 변환에 실패한 메시지에는 입력한 값이 들어 있다.
                .map(error -> new FieldError(error.getField(), error.isBindingFailure() ? BAD_FORMAT : error.getDefaultMessage()));
    }

    /** 형식이 잘못된 JSON 필드의 이름. JSON 자체를 읽을 수 없으면 body */
    private static String jsonPath(Throwable cause) {
        String path = cause instanceof JacksonException e
                ? e.getPath().stream().map(JacksonException.Reference::getPropertyName).filter(Objects::nonNull).collect(Collectors.joining("."))
                : "";
        return path.isEmpty() ? "body" : path;
    }
}
