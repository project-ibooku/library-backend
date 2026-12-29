package org.duckdns.ibooku.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.util.JSONUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/** 국립중앙도서관 Open API */
@Component
@RequiredArgsConstructor
public class NationalLibraryClient {
    @Value("${api-key.nl}")
    private String KEY_NL;

    @Value("${api-url.nl}")
    private String URL_NL;

    private final ExternalApiClient externalApiClient;

    public JsonArray searchByKeyword(String keyword) {
        return search("&kwd={value}", keyword);
    }

    public JsonArray searchByIsbn(String isbn) {
        return search("&detailSearch=true&isbnOp=isbn&isbnCode={value}", isbn);
    }

    /** 제목 검색 결과를 국립중앙도서관의 JSON 구조 그대로 돌려준다. */
    public JsonObject searchTitles(String keyword) {
        ExternalApiException.requireKey("KEY_NL", KEY_NL);
        JsonObject response = externalApiClient.get(UriComponentsBuilder
                .fromUriString(URL_NL + "/NL/search/openApi/search.do?key={key}&kwd={keyword}&srchTarget=title&pageSize=10&systemType=오프라인자료&apiType=json")
                .encode()
                .buildAndExpand(KEY_NL, keyword)
                .toUri());
        // 결과가 없으면 result가 null일 수 있으므로 total도 정상 응답으로 본다.
        if (response.get("result") instanceof JsonArray || response.has("total")) {
            return JSONUtils.removeKey(response, KEY_NL);
        }
        throw new ExternalApiException("국립중앙도서관 API가 오류로 응답했습니다.");
    }

    private JsonArray search(String condition, String value) {
        JsonObject response = externalApiClient.get(UriComponentsBuilder
                        .fromUriString(URL_NL + "/NL/search/openApi/search.do?key={key}&systemType=오프라인자료&pageNum=1&pageSize=30&apiType=json" + condition)
                        .encode()
                        .buildAndExpand(Map.of("key", KEY_NL, "value", value))
                        .toUri());
        if (response.get("result") instanceof JsonArray result) {
            return result;
        }
        if (response.has("total")) {
            return new JsonArray(); // 결과가 없으면 result가 null일 수 있다.
        }
        throw new ExternalApiException("국립중앙도서관 API 응답에 result가 없습니다.");
    }
}
