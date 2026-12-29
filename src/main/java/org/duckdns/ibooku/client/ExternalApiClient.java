package org.duckdns.ibooku.client;

import com.google.gson.JsonObject;
import org.duckdns.ibooku.util.JSONUtils;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;

/** 외부 도서 API를 호출하고 JSON 응답을 돌려준다. */
@Component
public class ExternalApiClient {
    private final RestClient restClient;

    public ExternalApiClient() {
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.restClient = RestClient.builder()
                .requestFactory(new JdkClientHttpRequestFactory(httpClient))
                .build();
    }

    public JsonObject get(URI uri) {
        // 응답의 Content-Type이 정확하지 않아도 되도록 본문을 직접 UTF-8로 읽는다.
        byte[] body = restClient.get().uri(uri).retrieve().body(byte[].class);
        return JSONUtils.parse(new String(body, StandardCharsets.UTF_8));
    }
}
