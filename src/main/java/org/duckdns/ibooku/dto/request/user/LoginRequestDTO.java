package org.duckdns.ibooku.dto.request.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.duckdns.ibooku.util.StringUtils;

@Schema(description = "로그인 요청")
public record LoginRequestDTO(
        @Schema(description = "이메일", example = "demo1@example.com")
        @NotBlank @Size(min = 1, max = 200) String email,

        @Schema(description = "비밀번호", example = "Demo1234!")
        @NotBlank @Size(min = 1, max = 200) String password
) {
    /** 비밀번호를 로그에 남기지 않는다. */
    @Override
    public String toString() {
        return "LoginRequestDTO[email=" + StringUtils.maskEmail(email) + "]";
    }
}
