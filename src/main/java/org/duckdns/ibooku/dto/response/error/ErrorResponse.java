package org.duckdns.ibooku.dto.response.error;

import io.swagger.v3.oas.annotations.media.Schema;
import org.duckdns.ibooku.error.FieldError;

import java.time.OffsetDateTime;
import java.util.List;

/** 문서용 스키마. 실제 오류 본문은 ApiErrorAttributes가 만든다. */
@Schema(description = "공통 오류 응답")
public record ErrorResponse(
        @Schema(description = "오류가 난 시각(UTC, ISO 8601)", example = "2024-08-25T01:00:00.000+00:00", requiredMode = Schema.RequiredMode.REQUIRED)
        OffsetDateTime timestamp,

        @Schema(description = "HTTP 상태 코드", example = "400", requiredMode = Schema.RequiredMode.REQUIRED)
        int status,

        @Schema(description = "HTTP 상태 이름", example = "Bad Request", requiredMode = Schema.RequiredMode.REQUIRED)
        String error,

        @Schema(description = "요청 경로", example = "/book/info", requiredMode = Schema.RequiredMode.REQUIRED)
        String path,

        @Schema(description = "오류 종류. 앱은 이 값으로 오류를 구분한다.", example = "INVALID_INPUT", requiredMode = Schema.RequiredMode.REQUIRED)
        String code,

        @Schema(description = "사용자에게 보여줄 수 있는 안내", example = "입력 값이 올바르지 않습니다.", requiredMode = Schema.RequiredMode.REQUIRED)
        String message,

        @Schema(description = "잘못된 입력 항목. code가 INVALID_INPUT일 때만 있고, 항목을 특정할 수 없으면 빈 배열이다.")
        List<FieldError> errors
) {
}
