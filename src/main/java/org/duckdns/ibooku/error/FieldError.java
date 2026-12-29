package org.duckdns.ibooku.error;

import io.swagger.v3.oas.annotations.media.Schema;

/** 잘못된 입력 항목. 입력한 값은 담지 않는다. */
@Schema(description = "잘못된 입력 항목")
public record FieldError(
        @Schema(description = "요청 값의 이름. 본문을 읽을 수 없으면 body", example = "nickname", requiredMode = Schema.RequiredMode.REQUIRED)
        String field,

        @Schema(description = "잘못된 이유", example = "크기가 1에서 20 사이여야 합니다", requiredMode = Schema.RequiredMode.REQUIRED)
        String message
) {
}
