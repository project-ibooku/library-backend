package org.duckdns.ibooku.dto.response.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(description = "로그인한 회원 정보와 토큰")
@Builder
public record LoginResponseDTO(
        @Schema(description = "이메일", example = "demo1@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,

        @Schema(description = "성별. M은 남성, F는 여성", example = "F", requiredMode = Schema.RequiredMode.REQUIRED)
        String gender,

        @Schema(description = "생년월일(yyyyMMdd)", example = "19990101", requiredMode = Schema.RequiredMode.REQUIRED)
        String birth,

        @Schema(description = "닉네임", example = "데모일", requiredMode = Schema.RequiredMode.REQUIRED)
        String nickname,

        @Schema(description = "이전 앱과의 호환을 위한 값. 항상 true", example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean result,

        @Schema(description = "로그인이 필요한 API에 `Authorization: Bearer` 헤더로 보내는 토큰", example = "header.payload.signature", requiredMode = Schema.RequiredMode.REQUIRED)
        String accessToken,

        @Schema(description = "토큰이 만료될 때까지 남은 시간(초)", example = "86400", requiredMode = Schema.RequiredMode.REQUIRED)
        Long expiresIn
) {
}
