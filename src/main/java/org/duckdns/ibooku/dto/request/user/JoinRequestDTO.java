package org.duckdns.ibooku.dto.request.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@ToString(exclude = "password")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class JoinRequestDTO {
    @NotBlank
    @Email
    @Size(max = 200)
    private String email;

    @NotBlank
    @Size(min = 8, max = 72)
    private String password;

    @NotNull
    @Pattern(regexp = "[MF]")
    private String gender;

    @NotNull
    @Pattern(regexp = "\\d{8}")
    private String birth;

    @NotBlank
    @Size(max = 20)
    private String nickname;
}
