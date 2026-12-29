package org.duckdns.ibooku.service.user;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

/** 로그인할 때 발급하는 서명된 토큰(JWT, HS256). 토큰에는 이메일 대신 사용자 번호만 담는다. */
@Slf4j
@Service
public class AccessTokenService {
    public static final Duration VALIDITY = Duration.ofHours(24);

    private static final MacAlgorithm ALGORITHM = MacAlgorithm.HS256;
    private static final int MIN_SECRET_BYTES = 32;
    private static final String ISSUER = "ibooku";

    private final DefaultBearerTokenResolver tokenResolver = new DefaultBearerTokenResolver();
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;

    public AccessTokenService(@Value("${jwt.secret}") String secret) {
        SecretKey key = new SecretKeySpec(secretBytes(secret), "HmacSHA256");
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(ALGORITHM).build();
        jwtDecoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        this.decoder = jwtDecoder;
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    public String issue(int userId) {
        return issue(userId, Instant.now());
    }

    String issue(int userId, Instant issuedAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(String.valueOf(userId))
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plus(VALIDITY))
                .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(ALGORITHM).type("JWT").build(), claims)).getTokenValue();
    }

    public static int userId(Jwt token) {
        return Integer.parseInt(token.getSubject());
    }

    /** 로그인이 선택인 API에서 쓴다. 토큰이 없거나 만료됐거나 잘못됐으면 null(비로그인)이다. */
    public Integer findUserId(HttpServletRequest request) {
        try {
            String token = tokenResolver.resolve(request);
            return token == null ? null : userId(decoder.decode(token));
        } catch (JwtException | OAuth2AuthenticationException e) {
            return null;
        }
    }

    /** Spring Security가 로그인이 필요한 API의 토큰을 검증할 때 쓴다. */
    @Bean
    JwtDecoder jwtDecoder() {
        return decoder;
    }

    private static byte[] secretBytes(String secret) {
        if (secret.isBlank()) {
            log.warn("JWT_SECRET이 없어 임의의 키로 토큰을 서명합니다. 서버를 재시작하면 모든 사용자가 다시 로그인해야 합니다.");
            byte[] random = new byte[MIN_SECRET_BYTES];
            new SecureRandom().nextBytes(random);
            return random;
        }
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET은 " + MIN_SECRET_BYTES + "바이트 이상이어야 합니다.");
        }
        return bytes;
    }
}
