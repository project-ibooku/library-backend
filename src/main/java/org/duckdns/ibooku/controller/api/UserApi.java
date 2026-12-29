package org.duckdns.ibooku.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.duckdns.ibooku.dto.request.user.JoinRequestDTO;
import org.duckdns.ibooku.dto.request.user.LoginRequestDTO;
import org.duckdns.ibooku.dto.request.user.SendEmailRequestDTO;
import org.duckdns.ibooku.dto.request.user.ValidateEmailRequestDTO;
import org.duckdns.ibooku.dto.response.user.LoginResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import static org.duckdns.ibooku.config.OpenAPI30Configuration.ALREADY_EXISTS;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.BAD_GATEWAY;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.BAD_REQUEST;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.EMAIL_NOT_VERIFIED;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.INVALID_CREDENTIALS;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.TOO_MANY_REQUESTS;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.UNSUPPORTED_MEDIA_TYPE;

/** 회원 API의 주소, 요청 값, 문서를 정의한다. 처리는 UserController가 한다. */
@Tag(name = "회원", description = "이메일을 인증해 가입하고 로그인한다. 순서는 인증 코드 발송, 인증 코드 확인, 가입이다.")
@RequestMapping("/user")
public interface UserApi {
    @Operation(operationId = "sendEmailCode", summary = "인증 코드 발송", description = """
            6자리 인증 코드를 메일로 보낸다. 코드는 5분 동안 유효하다.
            이메일마다 10분에 5번까지 보낼 수 있다.
            """)
    @ApiResponse(responseCode = "200", description = "발송 성공. 항상 true", content = @Content(
            schema = @Schema(type = "boolean"),
            examples = {
                    @ExampleObject(name = "발송 성공", value = "true")
            }))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "415", ref = UNSUPPORTED_MEDIA_TYPE)
    @ApiResponse(responseCode = "429", ref = TOO_MANY_REQUESTS)
    @ApiResponse(responseCode = "502", ref = BAD_GATEWAY)
    @PostMapping("/send-email")
    boolean sendEmail(@Valid @RequestBody SendEmailRequestDTO sendEmailRequest);

    @Operation(operationId = "verifyEmailCode", summary = "인증 코드 확인", description = """
            가장 최근에 받은 코드와 같은지 확인한다. 인증한 뒤 30분 안에 가입해야 한다.
            이메일마다 10분에 5번까지 확인할 수 있고, 새 코드를 받으면 횟수가 초기화된다.
            """)
    @ApiResponse(responseCode = "200", description = "코드가 맞으면 true, 틀리거나 만료됐으면 false", content = @Content(
            schema = @Schema(type = "boolean"),
            examples = {
                    @ExampleObject(name = "인증 성공", value = "true"),
                    @ExampleObject(name = "코드 불일치 또는 만료", value = "false")
            }))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "415", ref = UNSUPPORTED_MEDIA_TYPE)
    @ApiResponse(responseCode = "429", ref = TOO_MANY_REQUESTS)
    @PostMapping("/validate-email")
    boolean validateEmail(@Valid @RequestBody ValidateEmailRequestDTO validateEmailRequest);

    @Operation(operationId = "join", summary = "가입", description = """
            인증 코드를 확인한 이메일로 가입한다.
            이미 쓰는 이메일이면 409(`EMAIL_EXISTS`), 이미 쓰는 닉네임이면 409(`NICKNAME_EXISTS`)로 응답한다.
            이메일 인증을 하지 않았거나 인증한 지 30분이 지났으면 403(`EMAIL_NOT_VERIFIED`)으로 응답한다.
            """)
    @ApiResponse(responseCode = "200", description = "가입 성공. 항상 true", content = @Content(
            schema = @Schema(type = "boolean"),
            examples = {
                    @ExampleObject(name = "가입 성공", value = "true")
            }))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "403", ref = EMAIL_NOT_VERIFIED)
    @ApiResponse(responseCode = "409", ref = ALREADY_EXISTS)
    @ApiResponse(responseCode = "415", ref = UNSUPPORTED_MEDIA_TYPE)
    @PostMapping("/join")
    boolean join(@Valid @RequestBody JoinRequestDTO joinRequest);

    @Operation(operationId = "login", summary = "로그인", description = """
            이메일과 비밀번호를 확인하고 회원 정보를 돌려준다.
            성공하면 24시간 동안 쓸 수 있는 `accessToken`을 발급한다. 로그인이 필요한 API에 `Authorization: Bearer` 헤더로 보낸다.
            가입하지 않은 이메일이거나 비밀번호가 틀리면 구분하지 않고 401(`INVALID_CREDENTIALS`)로 응답한다.
            같은 IP와 이메일로 10분에 10번까지 시도할 수 있고, 성공하면 횟수가 초기화된다.
            """)
    @ApiResponse(responseCode = "200", description = "로그인 성공", content = @Content(schema = @Schema(implementation = LoginResponseDTO.class), examples = {
            @ExampleObject(name = "로그인 성공", value = """
                    {
                      "email": "demo1@example.com",
                      "gender": "F",
                      "birth": "19990101",
                      "nickname": "데모일",
                      "result": true,
                      "accessToken": "header.payload.signature",
                      "expiresIn": 86400
                    }
                    """)
    }))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "401", ref = INVALID_CREDENTIALS)
    @ApiResponse(responseCode = "415", ref = UNSUPPORTED_MEDIA_TYPE)
    @ApiResponse(responseCode = "429", ref = TOO_MANY_REQUESTS)
    @PostMapping("/login")
    LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO loginRequest, HttpServletRequest request);

    @Operation(operationId = "checkEmail", summary = "이메일 중복 확인", description = """
            가입된 이메일인지 확인한다. 이메일 형식은 검사하지 않는다.
            """)
    @ApiResponse(responseCode = "200", description = "이미 가입된 이메일이면 true, 쓸 수 있으면 false", content = @Content(
            schema = @Schema(type = "boolean"),
            examples = {
                    @ExampleObject(name = "이미 가입됨", value = "true"),
                    @ExampleObject(name = "사용 가능", value = "false")
            }))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @GetMapping("/email-check")
    boolean emailCheck(
            @Parameter(description = "확인할 이메일", example = "demo1@example.com")
            @RequestParam @Size(max = 200) String email);

    @Operation(operationId = "checkNickname", summary = "닉네임 중복 확인", description = """
            사용 중인 닉네임인지 확인한다. 가입할 때는 20자까지만 쓸 수 있다.
            """)
    @ApiResponse(responseCode = "200", description = "이미 사용 중이면 true, 쓸 수 있으면 false", content = @Content(
            schema = @Schema(type = "boolean"),
            examples = {
                    @ExampleObject(name = "이미 사용 중", value = "true"),
                    @ExampleObject(name = "사용 가능", value = "false")
            }))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @GetMapping("/nickname-check")
    boolean nicknameCheck(
            @Parameter(description = "확인할 닉네임", example = "데모일")
            @RequestParam @Size(max = 200) String nickname);
}
