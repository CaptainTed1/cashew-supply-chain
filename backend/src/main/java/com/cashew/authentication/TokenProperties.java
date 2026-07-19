package com.cashew.authentication;

import com.cashew.config.Env;
import java.time.Duration;
import org.springframework.stereotype.Component;

/**
 * Single source of truth for token lifetimes, shared by {@link JwtService} (JWT expiry) and {@link
 * TokenService} (Redis TTL) so the two can never drift. Defaults to 15 min / 30 days; override via
 * the {@code CASHEW_ACCESS_TTL_MINUTES} and {@code CASHEW_REFRESH_TTL_DAYS} environment variables.
 */
@Component
public class TokenProperties {

  private final Duration accessTtl;
  private final Duration refreshTtl;

  public TokenProperties() {
    this.accessTtl = Duration.ofMinutes(Env.getLong("CASHEW_ACCESS_TTL_MINUTES", 15));
    this.refreshTtl = Duration.ofDays(Env.getLong("CASHEW_REFRESH_TTL_DAYS", 30));
  }

  public Duration getAccessTtl() {
    return accessTtl;
  }

  public Duration getRefreshTtl() {
    return refreshTtl;
  }
}
