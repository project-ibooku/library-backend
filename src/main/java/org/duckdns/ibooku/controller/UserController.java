package org.duckdns.ibooku.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.controller.api.UserApi;
import org.duckdns.ibooku.dto.request.user.JoinRequestDTO;
import org.duckdns.ibooku.dto.request.user.LoginRequestDTO;
import org.duckdns.ibooku.dto.request.user.SendEmailRequestDTO;
import org.duckdns.ibooku.dto.request.user.ValidateEmailRequestDTO;
import org.duckdns.ibooku.dto.response.user.LoginResponseDTO;
import org.duckdns.ibooku.entity.user.User;
import org.duckdns.ibooku.service.user.AccessTokenService;
import org.duckdns.ibooku.service.user.UserService;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserController implements UserApi {
    private final UserService userService;
    private final AccessTokenService accessTokenService;

    @Override
    public boolean sendEmail(SendEmailRequestDTO sendEmailRequest) {
        return userService.sendEmail(sendEmailRequest.email());
    }

    @Override
    public boolean validateEmail(ValidateEmailRequestDTO validateEmailRequest) {
        return userService.validateEmail(validateEmailRequest);
    }

    @Override
    public boolean join(JoinRequestDTO joinRequest) {
        return userService.join(joinRequest);
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO loginRequest, HttpServletRequest request) {
        User user = userService.login(loginRequest, request.getRemoteAddr());

        if (user == null) {
            return LoginResponseDTO.builder()
                    .result(false)
                    .build();
        }

        return LoginResponseDTO.builder()
                .email(user.getEmail())
                .nickname(user.getNickname())
                .gender(user.getGender())
                .birth(user.getBirth())
                .result(true)
                .accessToken(accessTokenService.issue(user.getId()))
                .expiresIn(AccessTokenService.VALIDITY.toSeconds())
                .build();
    }

    @Override
    public boolean emailCheck(String email) {
        return userService.emailCheck(email);
    }

    @Override
    public boolean nicknameCheck(String nickname) {
        return userService.nicknameCheck(nickname);
    }
}
