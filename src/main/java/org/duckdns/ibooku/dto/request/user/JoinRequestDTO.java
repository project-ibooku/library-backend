package org.duckdns.ibooku.dto.request.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.duckdns.ibooku.util.StringUtils;

@Schema(description = "가입 요청")
public record JoinRequestDTO(
        @Schema(description = "인증을 마친 이메일", example = "demo1@example.com")
        @NotBlank @Email @Size(min = 1, max = 200) String email,

        @Schema(description = "비밀번호. UTF-8로 72바이트 이하여야 하므로 한글은 24자까지 쓸 수 있다.", example = "Demo1234!")
        @NotBlank @Size(min = 8, max = 72) String password,

        @Schema(description = "성별. M은 남성, F는 여성", example = "F")
        @NotNull @Pattern(regexp = "^[MF]$", message = "M 또는 F여야 합니다") String gender,

        @Schema(description = "생년월일(yyyyMMdd). 실제로 있는 날짜이고 오늘(한국 시간)보다 뒤가 아니어야 한다.", example = "19990101")
        @NotNull @Pattern(regexp = "^\\d{8}$", message = "yyyyMMdd 형식이어야 합니다") @BirthDate String birth,

        @Schema(description = "다른 사용자와 겹치지 않는 닉네임", example = "데모일")
        @NotBlank @Size(min = 1, max = 20) String nickname
) {
    /** 비밀번호와 개인정보를 로그에 남기지 않는다. */
    @Override
    public String toString() {
        return "JoinRequestDTO[email=" + StringUtils.maskEmail(email) + "]";
    }
}
