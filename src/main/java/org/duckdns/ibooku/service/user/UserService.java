package org.duckdns.ibooku.service.user;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.duckdns.ibooku.client.ExternalApiException;
import org.duckdns.ibooku.dto.request.user.JoinRequestDTO;
import org.duckdns.ibooku.dto.request.user.LoginRequestDTO;
import org.duckdns.ibooku.dto.request.user.ValidateEmailRequestDTO;
import org.duckdns.ibooku.entity.user.Email;
import org.duckdns.ibooku.entity.user.User;
import org.duckdns.ibooku.error.ApiException;
import org.duckdns.ibooku.error.ErrorCode;
import org.duckdns.ibooku.repository.EmailRepository;
import org.duckdns.ibooku.repository.UserRepository;
import org.duckdns.ibooku.util.AttemptLimiter;
import org.duckdns.ibooku.util.StringUtils;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");
    private static final int CODE_LENGTH = 6;
    private static final Duration CODE_VALIDITY = Duration.ofMinutes(5);
    private static final Duration VERIFIED_VALIDITY = Duration.ofMinutes(30); // 인증 후 가입 정보를 입력할 시간
    private static final String VERIFIED_PREFIX = "VERIFIED:"; // 인증을 마친 코드 앞에 붙인다. DB 스키마를 바꾸지 않기 위해 code 컬럼을 쓴다.
    private static final Duration LIMIT_WINDOW = Duration.ofMinutes(10);
    private static final int SEND_LIMIT = 5;
    private static final int VALIDATE_LIMIT = 5;
    private static final int LOGIN_LIMIT = 10;
    private static final int BCRYPT_MAX_BYTES = 72;

    private final UserRepository userRepository;
    private final EmailRepository emailRepository;
    private final JavaMailSender javaMailSender;
    private final AttemptLimiter attemptLimiter;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final String unknownUserPassword = passwordEncoder.encode("unknown");
    private final SecureRandom random = new SecureRandom();

    public boolean sendEmail(String email) {
        attemptLimiter.acquire(limitKey("send", email), SEND_LIMIT, LIMIT_WINDOW);

        String code = generateCode();
        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, false, "UTF-8");
            mimeMessageHelper.setTo(email); // 메일 수신자
            mimeMessageHelper.setSubject("아이북유 이메일 인증 코드입니다."); // 메일 제목
            mimeMessageHelper.setText("이메일 인증 코드는 [" + code + "] 입니다.", false); // 메일 본문 내용, HTML 여부
            javaMailSender.send(mimeMessage);
        } catch (MessagingException | MailException e) {
            log.error("인증 메일 발송 실패: {} ({})", StringUtils.maskEmail(email), e.getClass().getSimpleName());
            throw new ExternalApiException("인증 메일을 보내지 못했습니다.");
        }

        emailRepository.save(Email.builder()
                        .email(email)
                        .code(code)
                        .build());
        attemptLimiter.reset(limitKey("validate", email));
        log.info("인증 메일 발송 성공: {}", StringUtils.maskEmail(email));

        return true;
    }

    /** 코드가 맞으면 인증을 마친 것으로 기록한다. 이 기록이 있어야 가입할 수 있다. */
    public boolean validateEmail(ValidateEmailRequestDTO validateEmailRequest) {
        attemptLimiter.acquire(limitKey("validate", validateEmailRequest.email()), VALIDATE_LIMIT, LIMIT_WINDOW);

        ZonedDateTime since = ZonedDateTime.now(ZONE).minus(CODE_VALIDITY);
        Email email = emailRepository.findLatestEmailByEmailWithinFiveMinutes(validateEmailRequest.email(), since);
        if (email == null) {
            return false;
        }

        String code = email.getCode();
        if (code.startsWith(VERIFIED_PREFIX)) {
            // 이미 인증한 코드를 다시 보낸 경우(앱의 재시도)
            return code.substring(VERIFIED_PREFIX.length()).equals(validateEmailRequest.code());
        }
        if (!code.equals(validateEmailRequest.code())) {
            return false;
        }

        email.setCode(VERIFIED_PREFIX + code);
        emailRepository.save(email);
        return true;
    }

    private String generateCode() {
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < CODE_LENGTH; i++) {
            if (random.nextBoolean()) {
                code.append((char) ('a' + random.nextInt(26)));
            } else {
                code.append(random.nextInt(10));
            }
        }

        return code.toString();
    }

    @Transactional
    public boolean join(JoinRequestDTO joinRequest) {
        if (joinRequest.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw ApiException.invalidInput("password", "비밀번호가 너무 깁니다.");
        }
        if (userRepository.existsByEmail(joinRequest.email())) {
            throw new ApiException(ErrorCode.EMAIL_EXISTS);
        }
        if (userRepository.existsByNickname(joinRequest.nickname())) {
            throw new ApiException(ErrorCode.NICKNAME_EXISTS);
        }

        Email verifiedEmail = emailRepository.findLatestVerifiedEmail(joinRequest.email(), ZonedDateTime.now(ZONE).minus(VERIFIED_VALIDITY));
        if (verifiedEmail == null) {
            log.warn("이메일 인증을 하지 않은 가입 요청을 거절했습니다: {}", StringUtils.maskEmail(joinRequest.email()));
            throw new ApiException(ErrorCode.EMAIL_NOT_VERIFIED);
        }

        userRepository.save(User.builder()
                .email(joinRequest.email())
                .password(passwordEncoder.encode(joinRequest.password()))
                .gender(joinRequest.gender())
                .birth(joinRequest.birth())
                .nickname(joinRequest.nickname())
                .build());
        emailRepository.delete(verifiedEmail); // 인증 기록은 한 번만 쓸 수 있다.

        return true;
    }

    public User login(LoginRequestDTO loginRequest, String clientAddress) {
        String limitKey = limitKey("login", loginRequest.email()) + ":" + clientAddress;
        attemptLimiter.acquire(limitKey, LOGIN_LIMIT, LIMIT_WINDOW);

        User user = userRepository.findFirstByEmailOrderByIdAsc(loginRequest.email());
        // 응답 시간으로 가입 여부를 알 수 없도록, 없는 계정도 비밀번호를 비교한다.
        boolean matches = passwordEncoder.matches(loginRequest.password(), user == null ? unknownUserPassword : user.getPassword());
        if (user == null || !matches) {
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
        }

        attemptLimiter.reset(limitKey);
        return user;
    }

    public boolean emailCheck(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean nicknameCheck(String nickname) {
        return userRepository.existsByNickname(nickname);
    }

    /** DB는 이메일의 대소문자를 구분하지 않으므로 제한도 같은 기준으로 센다. */
    private static String limitKey(String action, String email) {
        return action + ":" + email.toLowerCase(Locale.ROOT);
    }
}
