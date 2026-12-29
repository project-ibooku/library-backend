package org.duckdns.ibooku.dto.request.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "인증 코드 확인 요청")
public record ValidateEmailRequestDTO(
        @Schema(description = "인증 코드를 받은 이메일", example = "demo1@example.com")
        @NotBlank @Size(min = 1, max = 200) String email,

        @Schema(description = "메일로 받은 인증 코드(영문 소문자와 숫자 6자리)", example = "a1b2c3")
        @NotBlank @Size(min = 1, max = 50) String code
) {
}
