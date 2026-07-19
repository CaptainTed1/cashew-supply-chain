package com.cashew.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class TokenPropertiesTest {

  @Test
  void defaultsTo15MinutesAnd30Days() {
    // Only meaningful when the environment is not overriding the TTLs.
    assumeTrue(isBlank(System.getenv("CASHEW_ACCESS_TTL_MINUTES")));
    assumeTrue(isBlank(System.getenv("CASHEW_REFRESH_TTL_DAYS")));

    TokenProperties properties = new TokenProperties();

    assertThat(properties.getAccessTtl()).isEqualTo(Duration.ofMinutes(15));
    assertThat(properties.getRefreshTtl()).isEqualTo(Duration.ofDays(30));
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
