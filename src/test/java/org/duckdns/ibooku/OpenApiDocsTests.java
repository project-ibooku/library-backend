package org.duckdns.ibooku;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.duckdns.ibooku.error.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.BiConsumer;

import static org.assertj.core.api.Assertions.assertThat;

/** 새 API를 추가할 때 문서를 빠뜨리지 않았는지, 문서의 오류 형식이 실제와 같은지 확인한다. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class OpenApiDocsTests {
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    private JsonObject docs;

    @BeforeEach
    void setUp() throws Exception {
        docs = json(get("/v3/api-docs"));
    }

    @Test
    void Swagger_화면을_열_수_있다() throws Exception {
        for (String path : new String[]{"/swagger-ui/index.html", "/swagger-ui/swagger-ui-bundle.js", "/v3/api-docs/swagger-config"}) {
            assertThat(get(path).statusCode()).as(path).isEqualTo(200);
        }
    }

    @Test
    void 모든_API에_요약과_설명과_고유한_operationId가_있다() {
        Set<String> operationIds = new HashSet<>();
        forEachOperation((name, operation) -> {
            for (String field : new String[]{"operationId", "summary", "description"}) {
                assertThat(text(operation, field)).as(name + " " + field).isNotBlank();
            }
            assertThat(operationIds.add(text(operation, "operationId"))).as(name + " operationId 중복").isTrue();
            assertThat(operation.getAsJsonArray("tags")).as(name + " tags").hasSize(1);
        });
        assertThat(operationIds).hasSize(15);
    }

    @Test
    void 모든_매개변수와_필드에_설명과_스키마가_있다() {
        forEachOperation((name, operation) -> {
            if (operation.get("parameters") instanceof JsonArray parameters) {
                for (JsonElement element : parameters) {
                    JsonObject parameter = element.getAsJsonObject();
                    assertThat(text(parameter, "description")).as(name + " " + text(parameter, "name")).isNotBlank();
                    assertThat(parameter.has("schema")).isTrue();
                }
            }
        });
        docs.getAsJsonObject("components").getAsJsonObject("schemas").entrySet().forEach(schema -> {
            if (schema.getValue().getAsJsonObject().get("properties") instanceof JsonObject properties) {
                properties.entrySet().forEach(property ->
                        assertThat(text(property.getValue().getAsJsonObject(), "description")).as(schema.getKey() + "." + property.getKey()).isNotBlank());
            }
        });
    }

    @Test
    void 모든_응답에_JSON_스키마가_있다() {
        forEachOperation((name, operation) -> {
            JsonObject responses = operation.getAsJsonObject("responses");
            assertThat(responses.keySet()).as(name).contains("200", "400");
            if (operation.has("requestBody")) {
                assertThat(responses.keySet()).as(name).contains("415");
            }
            responses.entrySet().forEach(entry -> {
                JsonObject response = resolve(entry.getValue().getAsJsonObject());
                assertThat(text(response, "description")).as(name + " " + entry.getKey()).isNotBlank();
                JsonObject schema = response.getAsJsonObject("content").getAsJsonObject("application/json").getAsJsonObject("schema");
                assertThat(schema.has("$ref") || schema.has("items") || "boolean".equals(text(schema, "type")))
                        .as(name + " " + entry.getKey() + " schema").isTrue();
                assertThat(resolve(schema)).isNotNull();
            });
        });
    }

    @Test
    void 문서의_오류_형식이_실제_오류_본문과_같다() throws Exception {
        JsonObject schema = docs.getAsJsonObject("components").getAsJsonObject("schemas").getAsJsonObject("ErrorResponse");
        Set<String> fields = new TreeSet<>(schema.getAsJsonObject("properties").keySet());

        Set<String> required = new TreeSet<>();
        schema.getAsJsonArray("required").forEach(field -> required.add(field.getAsString()));

        Map<Integer, HttpResponse<String>> errors = Map.of(
                400, get("/book/info"),
                401, post("/review/write", "application/json", "{}"),
                404, get("/nope"),
                415, post("/user/login", "text/plain", "x"),
                502, post("/user/send-email", "application/json", "{\"email\": \"docs@example.com\"}"));
        for (Map.Entry<Integer, HttpResponse<String>> error : errors.entrySet()) {
            JsonObject body = json(error.getValue());
            assertThat(error.getValue().statusCode()).isEqualTo(error.getKey());
            assertThat(new TreeSet<>(body.keySet())).isEqualTo(error.getKey() == 400 ? fields : required);
            assertThat(text(body, "code")).isEqualTo(ErrorCode.of(error.getKey()).name());
            assertThat(body.get("status").getAsInt()).isEqualTo(error.getKey());
        }
    }

    @Test
    void 인증은_필요한_API에만_표시하고_서버_주소는_고정하지_않는다() {
        Map<String, String> security = new TreeMap<>();
        forEachOperation((name, operation) -> {
            if (operation.has("security")) {
                security.put(name, operation.get("security").toString());
            }
        });
        assertThat(security).isEqualTo(Map.of(
                "post /review/write", "[{\"bearerAuth\":[]}]",
                "get /review/list", "[{\"bearerAuth\":[]},{}]",
                "get /review/place", "[{\"bearerAuth\":[]},{}]"));
        assertThat(docs.getAsJsonArray("security")).isEmpty();
        assertThat(docs.getAsJsonArray("servers")).hasSize(1);
        assertThat(text(docs.getAsJsonArray("servers").get(0).getAsJsonObject(), "url")).isEqualTo("/");
    }

    private void forEachOperation(BiConsumer<String, JsonObject> consumer) {
        docs.getAsJsonObject("paths").entrySet().forEach(path ->
                path.getValue().getAsJsonObject().entrySet().forEach(method ->
                        consumer.accept(method.getKey() + " " + path.getKey(), method.getValue().getAsJsonObject())));
    }

    /** $ref가 있으면 문서 안의 실제 정의를 돌려준다. 정의가 없으면 null */
    private JsonObject resolve(JsonObject object) {
        if (!object.has("$ref")) {
            return object;
        }
        JsonObject target = docs;
        for (String key : text(object, "$ref").substring(2).split("/")) {
            target = target.getAsJsonObject(key);
        }
        return target;
    }

    private static String text(JsonObject object, String field) {
        return object.has(field) ? object.get(field).getAsString() : "";
    }

    private static JsonObject json(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private HttpResponse<String> get(String path) throws Exception {
        return HTTP.send(HttpRequest.newBuilder(uri(path)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String contentType, String body) throws Exception {
        return HTTP.send(HttpRequest.newBuilder(uri(path)).header("Content-Type", contentType)
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
