package org.duckdns.ibooku.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class StringUtilsTests {
    @ParameterizedTest
    @CsvSource({
            "abcdef@example.com, ab***@example.com",
            "abc@example.com, a***@example.com",
            "a@example.com, ***@example.com",
            "이메일아님, ***"
    })
    void 이메일을_가린다(String email, String expected) {
        assertThat(StringUtils.maskEmail(email)).isEqualTo(expected);
    }
}
