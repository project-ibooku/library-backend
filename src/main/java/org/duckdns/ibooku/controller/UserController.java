package org.duckdns.ibooku.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.dto.request.user.JoinRequestDTO;
import org.duckdns.ibooku.dto.request.user.LoginRequestDTO;
import org.duckdns.ibooku.dto.request.user.SendEmailRequestDTO;
import org.duckdns.ibooku.dto.request.user.ValidateEmailRequestDTO;
import org.duckdns.ibooku.dto.response.user.LoginResponseDTO;
import org.duckdns.ibooku.entity.user.User;
import org.duckdns.ibooku.service.user.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/send-email")
    public boolean sendEmail(@Valid @RequestBody SendEmailRequestDTO sendEmailRequest) {
        return userService.sendEmail(sendEmailRequest.getEmail());
    }

    @PostMapping("/validate-email")
    public boolean validateEmail(@Valid @RequestBody ValidateEmailRequestDTO validateEmailRequest) {
        return userService.validateEmail(validateEmailRequest);
    }

    @PostMapping("/join")
    public boolean join(@Valid @RequestBody JoinRequestDTO joinRequest) {
        return userService.join(joinRequest);
    }

    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO loginRequest, HttpServletRequest request) {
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
                .build();
    }

    @GetMapping("email-check")
    public boolean emailCheck(@RequestParam @Size(max = 200) String email) {
        return userService.emailCheck(email);
    }

    @GetMapping("nickname-check")
    public boolean nicknameCheck(@RequestParam @Size(max = 200) String nickname) {
        return userService.nicknameCheck(nickname);
    }
}
