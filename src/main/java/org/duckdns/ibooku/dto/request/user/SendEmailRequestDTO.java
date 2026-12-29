package org.duckdns.ibooku.dto.request.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendEmailRequestDTO(
        @NotBlank @Email @Size(max = 200) String email
) {
}
