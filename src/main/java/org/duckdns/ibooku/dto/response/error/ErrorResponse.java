package org.duckdns.ibooku.dto.response.error;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;

/** 문서용 스키마. 실제 오류 본문은 Spring Boot의 /error가 만든다. */
@Schema(description = "공통 오류 응답. 어떤 값이 잘못됐는지는 알려 주지 않는다.")
public record ErrorResponse(
        @Schema(description = "오류가 난 시각(UTC, ISO 8601)", example = "2024-08-25T01:00:00.000+00:00", requiredMode = Schema.RequiredMode.REQUIRED)
        OffsetDateTime timestamp,

        @Schema(description = "HTTP 상태 코드", example = "400", requiredMode = Schema.RequiredMode.REQUIRED)
        int status,

        @Schema(description = "HTTP 상태 이름", example = "Bad Request", requiredMode = Schema.RequiredMode.REQUIRED)
        String error,

        @Schema(description = "요청 경로", example = "/book/info", requiredMode = Schema.RequiredMode.REQUIRED)
        String path
) {
}
