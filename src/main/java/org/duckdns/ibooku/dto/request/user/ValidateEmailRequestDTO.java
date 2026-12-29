package org.duckdns.ibooku.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ValidateEmailRequestDTO(
        @NotBlank @Size(max = 200) String email,
        @NotBlank @Size(max = 50) String code
) {
}
