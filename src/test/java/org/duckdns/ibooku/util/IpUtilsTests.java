package org.duckdns.ibooku.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class IpUtilsTests {
    @ParameterizedTest
    @CsvSource({
            "192.0.2.1, 192.0.2.1",
            "2001:db8:1:2:3:4:5:6, 2001:db8:1:2",
            "2001:db8:1:2:9:9:9:9, 2001:db8:1:2",
            "::1, ::1"
    })
    void IPv6는_앞_64비트로_묶는다(String address, String expected) {
        assertThat(IpUtils.limitKey(address)).isEqualTo(expected);
    }
}
