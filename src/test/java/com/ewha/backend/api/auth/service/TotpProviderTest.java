package com.ewha.backend.api.auth.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TotpProviderTest {

    // RFC 6238 예제 키 "12345678901234567890"
    private static final String SECRET = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";

    @ParameterizedTest
    @CsvSource({"59, 287082", "1111111109, 081804", "1234567890, 005924", "2000000000, 279037"})
    @DisplayName("RFC 6238 예제와 같은 코드를 만든다")
    void rfcExamples(long epochSecond, String code) {
        assertThat(provider(epochSecond).findStep(SECRET, code)).hasValue(epochSecond / 30);
    }

    @Test
    @DisplayName("앞뒤 30초까지만 허용한다")
    void window() {
        assertThat(provider(59 + 30).findStep(SECRET, "287082")).isPresent();
        assertThat(provider(59 - 30).findStep(SECRET, "287082")).isPresent();
        assertThat(provider(59 + 60).findStep(SECRET, "287082")).isEmpty();
        assertThat(provider(59).findStep(SECRET, "")).isEmpty();
    }

    private static TotpProvider provider(long epochSecond) {
        return new TotpProvider(Clock.fixed(Instant.ofEpochSecond(epochSecond), ZoneOffset.UTC));
    }
}
