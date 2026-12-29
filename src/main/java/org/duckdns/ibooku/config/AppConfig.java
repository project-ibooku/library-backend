package org.duckdns.ibooku.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.List;

@Configuration
@EnableWebSecurity
public class AppConfig {
    // security 설정 활성화
    private static final String[] ALLOWED_ENDPOINT = {
            "/**"
    };

    /** 로그인 토큰이 꼭 필요한 API */
    private static final RequestMatcher LOGIN_REQUIRED = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/review/write");

    private final BearerTokenResolver bearerTokenResolver = new DefaultBearerTokenResolver();

    /** SecurityFilterChain : Spring Security 필터 체인에서 가장 첫 번째 필터
     * @param http : filterchain을 거치는 요청 http
     * @return http에 authorizedRequests 설정 추가 후 리런. 특정 url 접근 허용
     * @throws Exception
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // 필터체인 구성
        http.cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(LOGIN_REQUIRED).authenticated()
                        .requestMatchers(ALLOWED_ENDPOINT).permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(server -> server
                        // 다른 API는 만료된 토큰을 함께 보내도 401이 되지 않도록 토큰을 읽지 않는다.
                        .bearerTokenResolver(request -> LOGIN_REQUIRED.matches(request) ? bearerTokenResolver.resolve(request) : null)
                        .authenticationEntryPoint(AppConfig::unauthorized)
                        .jwt(Customizer.withDefaults()));
        return http.build();
    }

    /** 토큰이 없거나 잘못되면 다른 오류와 같은 형식의 401로 응답한다. */
    private static void unauthorized(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException {
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        response.sendError(HttpStatus.UNAUTHORIZED.value());
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${cors.allowed-origins}") List<String> allowedOrigins) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(List.of("HEAD", "GET", "POST", "PUT", "PATCH", "DELETE"));
        configuration.setAllowedHeaders(List.of("Authorization", "Cache-Control", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}