package org.duckdns.ibooku.util;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AttemptLimiterTests {
    private static final Duration WINDOW = Duration.ofMinutes(10);

    private Instant now = Instant.parse("2024-08-30T00:00:00Z");
    private final AttemptLimiter limiter = new AttemptLimiter(new Clock() {
        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    });

    @Test
    void 한도를_넘으면_거절하고_시간이_지나면_다시_허용한다() {
        limiter.acquire("a", 2, WINDOW);
        limiter.acquire("a", 2, WINDOW);
        assertThatThrownBy(() -> limiter.acquire("a", 2, WINDOW)).isInstanceOf(ResponseStatusException.class);
        assertThatCode(() -> limiter.acquire("b", 2, WINDOW)).doesNotThrowAnyException();

        now = now.plus(WINDOW);
        assertThatCode(() -> limiter.acquire("a", 2, WINDOW)).doesNotThrowAnyException();
    }

    @Test
    void 초기화하면_처음부터_다시_센다() {
        limiter.acquire("a", 1, WINDOW);
        limiter.reset("a");
        assertThatCode(() -> limiter.acquire("a", 1, WINDOW)).doesNotThrowAnyException();
    }
}
