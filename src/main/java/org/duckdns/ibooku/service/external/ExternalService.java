package org.duckdns.ibooku.service.external;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.client.LibraryBigdataClient;
import org.duckdns.ibooku.client.NationalLibraryClient;
import org.duckdns.ibooku.client.TmapClient;
import org.duckdns.ibooku.dto.request.external.PedestrianRouteRequestDTO;
import org.duckdns.ibooku.util.AttemptLimiter;
import org.duckdns.ibooku.util.IpUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 앱에 인증키를 넣지 않도록 정해진 외부 API만 대신 호출한다. */
@Service
@RequiredArgsConstructor
public class ExternalService {
    private static final Duration LIMIT_WINDOW = Duration.ofMinutes(1);
    private static final int KEYWORD_LIMIT = 60; // 앱이 입력할 때마다 호출하므로 넉넉히 둔다.
    private static final int KEYWORD_TOTAL_LIMIT = 600;
    private static final int POPULAR_LIMIT = 30;
    private static final int POPULAR_TOTAL_LIMIT = 60;
    private static final int ROUTE_LIMIT = 10;
    private static final int ROUTE_TOTAL_LIMIT = 100;

    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");
    private static final LocalDate MIN_DATE = LocalDate.of(2000, 1, 1);
    private static final int MAX_DAYS = 366;
    private static final Duration CACHE_DURATION = Duration.ofMinutes(10);
    private static final int MAX_CACHE_SIZE = 100;

    private final NationalLibraryClient nationalLibraryClient;
    private final LibraryBigdataClient libraryBigdataClient;
    private final TmapClient tmapClient;
    private final AttemptLimiter attemptLimiter;
    private final Map<Period, CachedBooks> popularBooks = new ConcurrentHashMap<>();

    public JsonObject keywords(String keyword, String clientAddress) {
        acquireClient("keywords", clientAddress, KEYWORD_LIMIT);
        acquireTotal("keywords", KEYWORD_TOTAL_LIMIT);
        return nationalLibraryClient.searchTitles(keyword.strip());
    }

    public JsonObject popularBooks(LocalDate startDt, LocalDate endDt, String clientAddress) {
        validatePeriod(startDt, endDt);
        acquireClient("popular-books", clientAddress, POPULAR_LIMIT);

        Period period = new Period(startDt, endDt);
        Instant now = Instant.now();
        CachedBooks cached = popularBooks.get(period);
        if (cached != null && now.isBefore(cached.expiresAt())) {
            return cached.books();
        }

        acquireTotal("popular-books", POPULAR_TOTAL_LIMIT);
        JsonObject books = libraryBigdataClient.popularBooks(startDt, endDt);
        popularBooks.values().removeIf(value -> !now.isBefore(value.expiresAt()));
        if (popularBooks.size() < MAX_CACHE_SIZE) {
            popularBooks.put(period, new CachedBooks(books, now.plus(CACHE_DURATION)));
        }
        return books;
    }

    public JsonObject pedestrianRoute(PedestrianRouteRequestDTO request, String clientAddress) {
        acquireClient("pedestrian-route", clientAddress, ROUTE_LIMIT);
        acquireTotal("pedestrian-route", ROUTE_TOTAL_LIMIT);
        return tmapClient.pedestrianRoute(request);
    }

    private void validatePeriod(LocalDate startDt, LocalDate endDt) {
        // 기기의 시간대가 달라 하루 앞선 날짜를 보낼 수 있다.
        LocalDate maxDate = LocalDate.now(ZONE).plusDays(1);
        if (startDt.isBefore(MIN_DATE) || endDt.isAfter(maxDate) || startDt.isAfter(endDt)
                || ChronoUnit.DAYS.between(startDt, endDt) > MAX_DAYS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "조회 기간이 올바르지 않습니다.");
        }
    }

    private void acquireClient(String api, String clientAddress, int limit) {
        attemptLimiter.acquire("external:" + api + ":" + IpUtils.limitKey(clientAddress), limit, LIMIT_WINDOW);
    }

    private void acquireTotal(String api, int limit) {
        attemptLimiter.acquire("external:" + api, limit, LIMIT_WINDOW);
    }

    private record Period(LocalDate startDt, LocalDate endDt) {
    }

    private record CachedBooks(JsonObject books, Instant expiresAt) {
    }
}
