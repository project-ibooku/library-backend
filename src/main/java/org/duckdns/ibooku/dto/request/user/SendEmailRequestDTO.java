package org.duckdns.ibooku.dto.request.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "인증 코드 발송 요청")
public record SendEmailRequestDTO(
        @Schema(description = "인증 코드를 받을 이메일", example = "demo1@example.com")
        @NotBlank @Email @Size(min = 1, max = 200) String email
) {
}
