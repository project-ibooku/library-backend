package org.duckdns.ibooku.client;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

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
