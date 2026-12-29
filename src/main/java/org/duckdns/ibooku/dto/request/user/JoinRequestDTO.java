package org.duckdns.ibooku.dto.request.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.duckdns.ibooku.util.StringUtils;

public record JoinRequestDTO(
        @NotBlank @Email @Size(max = 200) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull @Pattern(regexp = "[MF]") String gender,
        @NotNull @Pattern(regexp = "\\d{8}") String birth,
        @NotBlank @Size(max = 20) String nickname
) {
    /** 비밀번호와 개인정보를 로그에 남기지 않는다. */
    @Override
    public String toString() {
        return "JoinRequestDTO[email=" + StringUtils.maskEmail(email) + "]";
    }
}
