package org.duckdns.ibooku.config;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.duckdns.ibooku.dto.response.error.ErrorResponse;
import org.duckdns.ibooku.error.ErrorCode;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class OpenAPI30Configuration {
    /** 여러 API가 함께 쓰는 오류 응답. 각 API는 @ApiResponse의 ref로 참조한다. */
    public static final String BAD_REQUEST = "#/components/responses/BadRequest";
    public static final String UNAUTHORIZED = "#/components/responses/Unauthorized";
    public static final String INVALID_CREDENTIALS = "#/components/responses/InvalidCredentials";
    public static final String FORBIDDEN = "#/components/responses/Forbidden";
    public static final String EMAIL_NOT_VERIFIED = "#/components/responses/EmailNotVerified";
    public static final String BOOK_NOT_FOUND = "#/components/responses/BookNotFound";
    public static final String ALREADY_EXISTS = "#/components/responses/AlreadyExists";
    public static final String UNSUPPORTED_MEDIA_TYPE = "#/components/responses/UnsupportedMediaType";
    public static final String TOO_MANY_REQUESTS = "#/components/responses/TooManyRequests";
    public static final String BAD_GATEWAY = "#/components/responses/BadGateway";

    public static final String BEARER_AUTH = "bearerAuth";

    private static final String DESCRIPTION = """
            도서 검색, 위치 기반 리뷰, 주변 도서관의 대출 가능 여부를 제공하는 I Book U(아이북유) 앱의 백엔드 API입니다.

            - **인증**: `/user/login`이 돌려준 `accessToken`을 `Authorization: Bearer` 헤더로 보냅니다. 리뷰를 쓸 때는 꼭 필요하고, 리뷰를 조회할 때는 선택이며, 다른 API는 쓰지 않습니다.
            - **오류**: 오류 본문은 모두 `ErrorResponse` 형식의 JSON이고 `code`로 종류를 구분합니다. `Accept`에 `text/html`을 담으면 HTML로, JSON을 받지 않는 `Accept`를 담으면 본문 없는 406으로 응답합니다.
            - **웹 호출**: 허용하지 않은 출처(`Origin`)의 요청은 403과 `Invalid CORS request` 문자열로 응답합니다.
            - **예시**: 문서에 나오는 이름, 이메일, 도서관은 모두 지어낸 값입니다.
            """;

    @Bean
    public OpenAPI customizeOpenAPI() {
        Components components = new Components()
                .addResponses("BadRequest", error("필수 값이 없거나 형식 또는 허용 범위에 맞지 않음. 잘못된 항목은 errors에 있다.", ErrorCode.INVALID_INPUT))
                .addResponses("Unauthorized", error("토큰이 없거나 만료됐거나 잘못됨", ErrorCode.UNAUTHORIZED))
                .addResponses("Forbidden", error("본문의 email이 로그인한 사용자와 다름", ErrorCode.FORBIDDEN))
                .addResponses("InvalidCredentials", error("이메일 또는 비밀번호가 틀림", ErrorCode.INVALID_CREDENTIALS))
                .addResponses("EmailNotVerified", error("이메일 인증을 하지 않았거나 인증한 지 30분이 지남", ErrorCode.EMAIL_NOT_VERIFIED))
                .addResponses("BookNotFound", error("도서를 찾지 못함", ErrorCode.BOOK_NOT_FOUND))
                .addResponses("AlreadyExists", error("이미 가입된 이메일이거나 사용 중인 닉네임", ErrorCode.EMAIL_EXISTS, ErrorCode.NICKNAME_EXISTS))
                .addResponses("UnsupportedMediaType", error("요청 본문의 Content-Type이 application/json이 아님", ErrorCode.UNSUPPORTED_MEDIA_TYPE))
                .addResponses("TooManyRequests", error("호출 한도 초과. 한도는 각 API의 설명에 있다.", ErrorCode.TOO_MANY_REQUESTS))
                .addResponses("BadGateway", error("외부 API나 메일 서버의 오류 또는 시간 초과, 인증키 미설정", ErrorCode.EXTERNAL_API_ERROR))
                .addSecuritySchemes(BEARER_AUTH, new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")
                        .description("`/user/login`이 돌려준 accessToken"));
        ModelConverters.getInstance(true).readAll(ErrorResponse.class).forEach(components::addSchemas);

        return new OpenAPI()
                .info(new Info().title("I Book U(아이북유) API").description(DESCRIPTION).version("v1"))
                .addServersItem(new Server().url("/").description("이 문서를 연 서버"))
                .components(components)
                .security(List.of()); // 기본은 인증이 없다. 필요한 API에만 따로 표시한다.
    }

    /** 401로 응답하지 않는 API는 로그인이 선택이므로, 토큰 없이도 호출할 수 있다고 표시한다. */
    @Bean
    public OperationCustomizer optionalLoginCustomizer() {
        return (operation, handlerMethod) -> {
            if (operation.getSecurity() != null && !operation.getResponses().containsKey("401")) {
                operation.addSecurityItem(new SecurityRequirement());
            }
            return operation;
        };
    }

    private static ApiResponse error(String description, ErrorCode... errorCodes) {
        MediaType content = new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"));
        for (ErrorCode errorCode : errorCodes) {
            content.addExamples(errorCode.name(), new Example().value(example(errorCode)));
        }
        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json", content));
    }

    private static Map<String, Object> example(ErrorCode errorCode) {
        HttpStatus status = errorCode.getStatus();
        Map<String, Object> example = new LinkedHashMap<>();
        example.put("timestamp", "2024-08-25T01:00:00.000+00:00");
        example.put("status", status.value());
        example.put("error", status.getReasonPhrase());
        example.put("path", "/요청/경로");
        example.put("code", errorCode.name());
        example.put("message", errorCode.getMessage());
        if (errorCode == ErrorCode.INVALID_INPUT) {
            example.put("errors", List.of(Map.of("field", "요청_값의_이름", "message", "필수 값입니다.")));
        }
        return example;
    }
}
