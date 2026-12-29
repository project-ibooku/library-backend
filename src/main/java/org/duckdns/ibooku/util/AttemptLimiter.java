package org.duckdns.ibooku.util;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 같은 키로 일정 시간 안에 시도할 수 있는 횟수를 제한한다.
 * 서버 한 대의 메모리에만 저장하므로 재시작하면 초기화되고, 서버를 여러 대로 늘리면 공용 저장소가 필요하다.
 */
@Component
public class AttemptLimiter {
    private static final int MAX_KEYS = 100_000;

    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();
    private final Clock clock;

    public AttemptLimiter() {
        this(Clock.systemUTC());
    }

    AttemptLimiter(Clock clock) {
        this.clock = clock;
    }

    /** 시도 횟수를 1 늘리고, 한도를 넘으면 429로 응답한다. */
    public void acquire(String key, int limit, Duration window) {
        Instant now = clock.instant();
        if (attempts.size() >= MAX_KEYS) {
            attempts.values().removeIf(value -> !now.isBefore(value.expiresAt()));
            if (attempts.size() >= MAX_KEYS) {
                attempts.clear(); // 메모리가 끝없이 늘지 않게 한다.
            }
        }

        Attempts current = attempts.compute(key, (k, value) -> value == null || !now.isBefore(value.expiresAt())
                ? new Attempts(1, now.plus(window))
                : new Attempts(Math.min(value.count() + 1, limit + 1), value.expiresAt()));
        if (current.count() > limit) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "잠시 후 다시 시도해 주세요.");
        }
    }

    public void reset(String key) {
        attempts.remove(key);
    }

    private record Attempts(int count, Instant expiresAt) {
    }
}
