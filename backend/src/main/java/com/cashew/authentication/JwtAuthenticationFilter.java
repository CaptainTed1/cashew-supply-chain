package com.cashew.authentication;

import com.cashew.controller.ErrorResponse;
import com.cashew.exception.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;

@Component
public class JwtAuthenticationFilter implements Filter {

  private final JwtService jwtService;
  private final TokenService tokenService;
  private final ObjectMapper objectMapper;

  public JwtAuthenticationFilter(
      JwtService jwtService, TokenService tokenService, ObjectMapper objectMapper) {
    this.jwtService = jwtService;
    this.tokenService = tokenService;
    this.objectMapper = objectMapper;
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {

    HttpServletRequest httpRequest = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;

    String path = httpRequest.getRequestURI();

    // Public routes (login, register, health probe, ...) bypass auth.
    // The allow-list lives in PublicEndpoint, not in this filter.
    if (PublicEndpoint.matches(path)) {
      chain.doFilter(request, response);
      return;
    }

    String token = AuthConstants.extractBearerToken(httpRequest);
    if (token == null) {
      writeError(httpResponse, ErrorCode.UNAUTHORIZED, "Missing or invalid Authorization header");
      return;
    }

    // Reject revoked (logged-out) tokens.
    if (tokenService.isTokenBlacklisted(token)) {
      writeError(httpResponse, ErrorCode.TOKEN_REVOKED);
      return;
    }

    // The access token's presence in Redis proves it was issued by us and has
    // not expired (its TTL matches the token), so no separate signature verify
    // or DB lookup is needed on this hot path.
    Long userId = tokenService.getUserIdFromAccessToken(token);
    if (userId == null) {
      writeError(httpResponse, ErrorCode.TOKEN_INVALID, "Token not recognized");
      return;
    }

    httpRequest.setAttribute(AuthConstants.USER_ID_ATTRIBUTE, userId);
    httpRequest.setAttribute(AuthConstants.USER_ROLE_ATTRIBUTE, jwtService.getRole(token));

    chain.doFilter(request, response);
  }

  private void writeError(HttpServletResponse response, ErrorCode errorCode) throws IOException {
    writeError(response, errorCode, errorCode.getDefaultMessage());
  }

  private void writeError(HttpServletResponse response, ErrorCode errorCode, String message)
      throws IOException {
    response.setStatus(errorCode.getStatus().value());
    response.setContentType("application/json");
    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    objectMapper.writeValue(response.getWriter(), ErrorResponse.of(errorCode, message));
  }
}
