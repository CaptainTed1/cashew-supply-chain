package com.cashew.authentication;

import com.cashew.controller.ApiPaths;
import java.util.function.BiPredicate;

/**
 * Declarative allow-list of routes that bypass JWT authentication.
 *
 * <p>To expose a new public endpoint, add a single entry here — the {@link JwtAuthenticationFilter}
 * consults this enum and needs no changes. Anything not listed is protected by default.
 */
public enum PublicEndpoint {
  LOGIN(ApiPaths.AUTH + "/login", MatchMode.EXACT),
  REFRESH(ApiPaths.AUTH + "/refresh", MatchMode.EXACT),
  // Logout revokes Redis-stored credentials directly; requiring a still-valid
  // access token would make it unreachable once the access token expires,
  // stranding the 30-day refresh token as unrevocable.
  LOGOUT(ApiPaths.AUTH + "/logout", MatchMode.EXACT),
  USER_REGISTER(ApiPaths.USERS + "/register", MatchMode.EXACT),
  HEALTH(ApiPaths.HEALTH, MatchMode.EXACT);

  private final String path;
  private final MatchMode mode;

  PublicEndpoint(String path, MatchMode mode) {
    this.path = path;
    this.mode = mode;
  }

  /** Returns {@code true} when the request path matches any public endpoint. */
  public static boolean matches(String requestPath) {
    for (PublicEndpoint endpoint : values()) {
      if (endpoint.mode.test.test(requestPath, endpoint.path)) {
        return true;
      }
    }
    return false;
  }

  private enum MatchMode {
    EXACT(String::equals),
    PREFIX(String::startsWith);

    private final BiPredicate<String, String> test;

    MatchMode(BiPredicate<String, String> test) {
      this.test = test;
    }
  }
}
