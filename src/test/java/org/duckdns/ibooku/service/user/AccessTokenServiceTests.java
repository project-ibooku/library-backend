package org.duckdns.ibooku.service.user;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class AccessTokenServiceTests {
    private static final String SECRET = "0123456789abcdef0123456789abcdef";

    @Test
    void 같은_키로_서명하고_만료되지_않은_토큰만_받는다() {
        AccessTokenService service = new AccessTokenService(SECRET);

        assertThat(find(service, service.issue(7))).isEqualTo(7);
        assertThat(find(new AccessTokenService(SECRET), service.issue(7))).isEqualTo(7);
        assertThat(find(new AccessTokenService(SECRET + "x"), service.issue(7))).isNull();
        assertThat(find(service, service.issue(7, Instant.now().minus(AccessTokenService.VALIDITY).minusSeconds(120)))).isNull();
        assertThat(service.findUserId(new MockHttpServletRequest())).isNull();
    }

    @Test
    void 키가_없으면_임의의_키를_쓰고_짧으면_구동하지_않는다() {
        AccessTokenService service = new AccessTokenService("");
        assertThat(find(service, service.issue(7))).isEqualTo(7);
        assertThat(find(new AccessTokenService(""), service.issue(7))).isNull();
        assertThatIllegalStateException().isThrownBy(() -> new AccessTokenService("short"));
    }

    private static Integer find(AccessTokenService service, String token) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        return service.findUserId(request);
    }
}
