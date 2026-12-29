package org.duckdns.ibooku.dto.response.user;

import lombok.Builder;

@Builder
public record LoginResponseDTO(
        String email,
        String gender,
        String birth,
        String nickname,
        boolean result
) {
}
