package org.duckdns.ibooku.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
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

    private JsonArray search(String condition, String value) {
        JsonObject response = externalApiClient.get(UriComponentsBuilder
                        .fromUriString(URL_NL + "/NL/search/openApi/search.do?key={key}&systemType=오프라인자료&pageNum=1&pageSize=30&apiType=json" + condition)
                        .encode()
                        .buildAndExpand(Map.of("key", KEY_NL, "value", value))
                        .toUri());
        if (response.get("result") instanceof JsonArray result) {
            return result;
        }
        throw new ExternalApiException("국립중앙도서관 API 응답에 result가 없습니다.");
    }
}
