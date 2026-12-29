package org.duckdns.ibooku.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ValidateEmailRequestDTO {
    @NotBlank
    @Size(max = 200)
    private String email;

    @NotBlank
    @Size(max = 50)
    private String code;
}
