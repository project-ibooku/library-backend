package org.duckdns.ibooku.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.duckdns.ibooku.util.StringUtils;

public record LoginRequestDTO(
        @NotBlank @Size(max = 200) String email,
        @NotBlank @Size(max = 200) String password
) {
    /** 비밀번호를 로그에 남기지 않는다. */
    @Override
    public String toString() {
        return "LoginRequestDTO[email=" + StringUtils.maskEmail(email) + "]";
    }
}
