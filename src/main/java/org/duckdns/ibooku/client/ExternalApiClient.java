package org.duckdns.ibooku.client;

import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.duckdns.ibooku.util.JSONUtils;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** 외부 도서 API를 호출하고 JSON 응답을 돌려준다. */
@Slf4j
@Component
public class ExternalApiClient {
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);

    private final RestClient restClient;

    public ExternalApiClient() {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(READ_TIMEOUT);
        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }

    public JsonObject get(URI uri) {
        return exchange(uri, restClient.get().uri(uri));
    }

    /** JSON 본문을 보낸다. 인증키는 헤더로만 전달한다. */
    public JsonObject post(URI uri, String keyHeader, String key, JsonObject body) {
        return exchange(uri, restClient.post()
                .uri(uri)
                .header(keyHeader, key)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body.toString().getBytes(StandardCharsets.UTF_8)));
    }

    private JsonObject exchange(URI uri, RestClient.RequestHeadersSpec<?> request) {
        try {
            // 응답의 Content-Type이 정확하지 않아도 되도록 본문을 직접 UTF-8로 읽는다.
            byte[] body = request.retrieve().body(byte[].class);
            return JSONUtils.parse(new String(body, StandardCharsets.UTF_8));
        } catch (Exception e) {
            // 쿼리 문자열과 예외 메시지에는 인증키, 검색어, 위치가 들어갈 수 있으므로 남기지 않는다.
            String reason = e instanceof RestClientResponseException response
                    ? "HTTP " + response.getStatusCode().value()
                    : e.getClass().getSimpleName();
            log.error("외부 API 호출 실패: {}{} ({})", uri.getHost(), uri.getPath(), reason);
            throw new ExternalApiException("외부 API 호출 실패: " + uri.getHost());
        }
    }
}
