package org.duckdns.ibooku;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.duckdns.ibooku.entity.user.User;
import org.duckdns.ibooku.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** 앱이 구분해서 쓰는 오류 본문을 실제 HTTP 응답으로 확인한다. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ErrorResponseTests {
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final String JOIN = "{\"email\": \"%s\", \"password\": \"Demo1234!\", \"gender\": \"%s\", \"birth\": \"19990101\", \"nickname\": \"%s\"}";

    @LocalServerPort
    private int port;
    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        userRepository.save(User.builder().email("used@example.com").password("x").gender("M").birth("19990101").nickname("사용중").build());
    }

    @Test
    void 가입과_로그인_실패의_이유를_code로_알려준다() throws Exception {
        expect(post("/user/join", JOIN.formatted("used@example.com", "M", "새이름")), 409, "EMAIL_EXISTS");
        expect(post("/user/join", JOIN.formatted("new@example.com", "M", "사용중")), 409, "NICKNAME_EXISTS");
        expect(post("/user/join", JOIN.formatted("new@example.com", "M", "새이름")), 403, "EMAIL_NOT_VERIFIED");

        JsonObject wrongPassword = expect(post("/user/login", "{\"email\": \"used@example.com\", \"password\": \"y\"}"), 401, "INVALID_CREDENTIALS");
        JsonObject unknownUser = expect(post("/user/login", "{\"email\": \"nobody@example.com\", \"password\": \"y\"}"), 401, "INVALID_CREDENTIALS");
        wrongPassword.remove("timestamp");
        unknownUser.remove("timestamp");
        assertThat(wrongPassword).isEqualTo(unknownUser);
    }

    @Test
    void 입력_오류는_항목과_이유만_알려주고_입력한_값은_되돌려주지_않는다() throws Exception {
        assertThat(fields(post("/user/join", JOIN.formatted("비밀값", "비밀값", "비밀값")))).containsExactly("email", "gender");
        assertThat(fields(post("/user/login", "{}"))).containsExactly("email", "password");
        assertThat(fields(post("/user/login", "{\"비밀값\""))).containsExactly("body");
        assertThat(fields(post("/review/write", "{}", "Bearer x"), 401)).isEmpty();
        assertThat(fields(post("/external/pedestrian-route", "{\"startX\": \"비밀값\"}"))).containsExactly("startX");
        assertThat(fields(get("/book/info"))).containsExactly("isbn");
        assertThat(fields(get("/library/list?isbn=1&lat=secret&lon=1"))).containsExactly("lat");
        assertThat(fields(get("/library/list?isbn=1&lat=91&lon=181"))).containsExactly("lat", "lon");
        assertThat(fields(get("/external/popular-books?startDt=2024-08-01&endDt=2024-07-01"))).containsExactly("startDt");
    }

    private List<String> fields(HttpResponse<String> response) {
        return fields(response, 400);
    }

    private List<String> fields(HttpResponse<String> response, int status) {
        JsonObject body = expect(response, status, status == 400 ? "INVALID_INPUT" : "UNAUTHORIZED");
        assertThat(response.body()).doesNotContain("비밀값", "secret");
        assertThat(body.has("errors")).isEqualTo(status == 400);
        List<String> fields = new ArrayList<>();
        if (status == 400) {
            for (JsonElement error : body.getAsJsonArray("errors")) {
                assertThat(error.getAsJsonObject().get("message").getAsString()).matches(".*[가-힣].*");
                fields.add(error.getAsJsonObject().get("field").getAsString());
            }
        }
        return fields.stream().sorted().toList();
    }

    private static JsonObject expect(HttpResponse<String> response, int status, String code) {
        assertThat(response.statusCode()).as(response.body()).isEqualTo(status);
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertThat(body.get("status").getAsInt()).isEqualTo(status);
        assertThat(body.get("code").getAsString()).isEqualTo(code);
        assertThat(body.get("message").getAsString()).isNotBlank();
        return body;
    }

    private HttpResponse<String> get(String path) throws Exception {
        return HTTP.send(HttpRequest.newBuilder(uri(path)).header("Accept-Language", "en").build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String body, String... authorization) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(uri(path)).header("Content-Type", "application/json").header("Accept-Language", "en");
        for (String value : authorization) {
            request.header("Authorization", value);
        }
        return HTTP.send(request.POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
