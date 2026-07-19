package com.cashew.authentication;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Single source of truth for the auth header/attribute names shared between the {@link
 * JwtAuthenticationFilter} (writer), {@link CurrentUserProvider} (reader), and {@link
 * AuthController}. Keeping these here avoids the silent breakage of a typo on one side not matching
 * the other.
 */
public final class AuthConstants {

  private AuthConstants() {}

  public static final String AUTHORIZATION_HEADER = "Authorization";
  public static final String BEARER_PREFIX = "Bearer ";

  /** Request attributes populated by the filter once a request is authenticated. */
  public static final String USER_ID_ATTRIBUTE = "authenticatedUserId";

  public static final String USER_ROLE_ATTRIBUTE = "authenticatedUserRole";

  /**
   * Extracts the bearer token from the {@code Authorization} header, or {@code null} when the
   * header is missing or not a bearer token.
   */
  public static String extractBearerToken(HttpServletRequest request) {
    String header = request.getHeader(AUTHORIZATION_HEADER);
    if (header == null || !header.startsWith(BEARER_PREFIX)) {
      return null;
    }
    return header.substring(BEARER_PREFIX.length());
  }
}
