package org.duckdns.ibooku.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.util.JSONUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;

/** 도서관 정보나루 Open API */
@Component
@RequiredArgsConstructor
public class LibraryBigdataClient {
    @Value("${api-key.library-bigdata}")
    private String KEY_LIBRARY_BIGDATA;

    @Value("${api-url.library-bigdata}")
    private String URL_LIBRARY_BIGDATA;

    private final ExternalApiClient externalApiClient;

    /** 도서 상세 조회 */
    public JsonObject bookDetail(String isbn) {
        return get("/api/srchDtlList?authKey={key}&isbn13={isbn}&format=json", isbn);
    }

    /** 도서관별 도서 소장 및 대출 가능 여부 조회 */
    public JsonObject bookExist(String libCode, String isbn) {
        return get("/api/bookExist?authKey={key}&libCode={libCode}&isbn13={isbn}&format=json", libCode, isbn);
    }

    /** 정보나루에 참여하는 도서관 목록 조회 */
    public JsonObject libraries(int page) {
        return get("/api/libSrch?authKey={key}&pageNo={page}&pageSize=10&format=json", page);
    }

    /** 기간별 인기 대출 도서를 정보나루의 JSON 구조 그대로 돌려준다. */
    public JsonObject popularBooks(LocalDate startDt, LocalDate endDt) {
        ExternalApiException.requireKey("KEY_LIBRARY_BIGDATA", KEY_LIBRARY_BIGDATA);
        JsonObject body = externalApiClient.get(UriComponentsBuilder
                .fromUriString(URL_LIBRARY_BIGDATA + "/api/loanItemSrch?authKey={key}&startDt={startDt}&endDt={endDt}&pageSize=10&format=json")
                .encode()
                .buildAndExpand(KEY_LIBRARY_BIGDATA, startDt, endDt)
                .toUri());
        if (body.get("response") instanceof JsonObject response && response.get("docs") instanceof JsonArray) {
            return JSONUtils.removeKey(body, KEY_LIBRARY_BIGDATA);
        }
        throw new ExternalApiException("도서관 정보나루 API가 오류로 응답했습니다.");
    }

    private JsonObject get(String path, Object... values) {
        Object[] variables = new Object[values.length + 1];
        variables[0] = KEY_LIBRARY_BIGDATA;
        System.arraycopy(values, 0, variables, 1, values.length);

        JsonObject body = externalApiClient.get(UriComponentsBuilder
                        .fromUriString(URL_LIBRARY_BIGDATA + path)
                        .encode()
                        .buildAndExpand(variables)
                        .toUri());
        if (body.get("response") instanceof JsonObject response) {
            return response;
        }
        throw new ExternalApiException("도서관 정보나루 API 응답에 response가 없습니다.");
    }
}
