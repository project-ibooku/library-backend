package org.duckdns.ibooku.config;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.servers.Server;
import org.duckdns.ibooku.dto.response.error.ErrorResponse;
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
    public static final String UNSUPPORTED_MEDIA_TYPE = "#/components/responses/UnsupportedMediaType";
    public static final String TOO_MANY_REQUESTS = "#/components/responses/TooManyRequests";
    public static final String BAD_GATEWAY = "#/components/responses/BadGateway";

    private static final String DESCRIPTION = """
            도서 검색, 위치 기반 리뷰, 주변 도서관의 대출 가능 여부를 제공하는 I Book U(아이북유) 앱의 백엔드 API입니다.

            - **인증**: 토큰 인증이 없습니다. 모든 API를 인증 없이 호출할 수 있고, 리뷰 API는 요청에 담긴 `email`을 그대로 사용자로 봅니다.
            - **오류**: 오류 본문은 모두 `ErrorResponse` 형식의 JSON입니다. `Accept`에 `text/html`을 담으면 HTML로, JSON을 받지 않는 `Accept`를 담으면 본문 없는 406으로 응답합니다.
            - **웹 호출**: 허용하지 않은 출처(`Origin`)의 요청은 403과 `Invalid CORS request` 문자열로 응답합니다.
            - **예시**: 문서에 나오는 이름, 이메일, 도서관은 모두 지어낸 값입니다.
            """;

    @Bean
    public OpenAPI customizeOpenAPI() {
        Components components = new Components()
                .addResponses("BadRequest", error(HttpStatus.BAD_REQUEST, "필수 값이 없거나 형식 또는 허용 범위에 맞지 않음"))
                .addResponses("UnsupportedMediaType", error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "요청 본문의 Content-Type이 application/json이 아님"))
                .addResponses("TooManyRequests", error(HttpStatus.TOO_MANY_REQUESTS, "호출 한도 초과. 한도는 각 API의 설명에 있다."))
                .addResponses("BadGateway", error(HttpStatus.BAD_GATEWAY, "외부 API나 메일 서버의 오류 또는 시간 초과, 인증키 미설정"));
        ModelConverters.getInstance(true).read(ErrorResponse.class).forEach(components::addSchemas);

        return new OpenAPI()
                .info(new Info().title("I Book U(아이북유) API").description(DESCRIPTION).version("v1"))
                .addServersItem(new Server().url("/").description("이 문서를 연 서버"))
                .components(components)
                .security(List.of()); // 인증이 없는 API임을 표준 형식으로 밝힌다.
    }

    private static ApiResponse error(HttpStatus status, String description) {
        Map<String, Object> example = new LinkedHashMap<>();
        example.put("timestamp", "2024-08-25T01:00:00.000+00:00");
        example.put("status", status.value());
        example.put("error", status.getReasonPhrase());
        example.put("path", "/요청/경로");

        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json", new MediaType()
                        .schema(new Schema<>().$ref("#/components/schemas/ErrorResponse"))
                        .example(example)));
    }
}
