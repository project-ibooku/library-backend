package org.duckdns.ibooku.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.dto.request.external.PedestrianRouteRequestDTO;
import org.duckdns.ibooku.util.JSONUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;

/** TMAP Open API */
@Component
@RequiredArgsConstructor
public class TmapClient {
    @Value("${api-key.tmap}")
    private String KEY_TMAP;

    @Value("${api-url.tmap}")
    private String URL_TMAP;

    private final ExternalApiClient externalApiClient;

    /** 보행자 경로를 TMAP의 JSON 구조 그대로 돌려준다. */
    public JsonObject pedestrianRoute(PedestrianRouteRequestDTO request) {
        ExternalApiException.requireKey("KEY_TMAP", KEY_TMAP);

        // 검증한 필드만 전달한다.
        JsonObject body = new JsonObject();
        body.addProperty("startX", request.startX());
        body.addProperty("startY", request.startY());
        body.addProperty("endX", request.endX());
        body.addProperty("endY", request.endY());
        body.addProperty("startName", request.startName());
        body.addProperty("endName", request.endName());

        JsonObject response = externalApiClient.post(URI.create(URL_TMAP + "/tmap/routes/pedestrian"), "appKey", KEY_TMAP, body);
        if (response.get("features") instanceof JsonArray) {
            return JSONUtils.removeKey(response, KEY_TMAP);
        }
        throw new ExternalApiException("TMAP API가 오류로 응답했습니다.");
    }
}
