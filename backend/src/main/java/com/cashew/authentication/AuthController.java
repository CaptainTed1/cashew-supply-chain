package com.cashew.authentication;

import com.cashew.controller.ApiPaths;
import com.cashew.controller.DataResponse;
import com.cashew.exception.ErrorCode;
import com.cashew.exception.ErrorMessages;
import com.cashew.exception.ResourceNotFoundException;
import com.cashew.exception.UnauthorizedException;
import com.cashew.user.User;
import com.cashew.user.UserResponse;
import com.cashew.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.AUTH)
public class AuthController {

  private final UserService userService;
  private final JwtService jwtService;
  private final TokenService tokenService;

  public AuthController(UserService userService, JwtService jwtService, TokenService tokenService) {
    this.userService = userService;
    this.jwtService = jwtService;
    this.tokenService = tokenService;
  }

  @PostMapping("/login")
  public ResponseEntity<DataResponse<AuthResponse>> login(
      @Valid @RequestBody LoginRequest request) {
    User user =
        userService
            .authenticate(request.username(), request.password())
            .orElseThrow(() -> new UnauthorizedException(ErrorCode.INVALID_CREDENTIALS));

    String accessToken = jwtService.generateAccessToken(user);
    String refreshToken = jwtService.generateRefreshToken(user);
    tokenService.storeAccessToken(accessToken, user.getId());
    tokenService.storeRefreshToken(refreshToken, user.getId());
    AuthResponse authResponse =
        new AuthResponse(accessToken, refreshToken, UserResponse.from(user));
    return ResponseEntity.ok(DataResponse.of(authResponse));
  }

  @PostMapping("/refresh")
  public ResponseEntity<DataResponse<AuthResponse>> refreshToken(
      HttpServletRequest request, @Valid @RequestBody RefreshTokenRequest refreshRequest) {
    String oldRefreshToken = refreshRequest.refreshToken();

    if (oldRefreshToken == null
        || !jwtService.validateToken(oldRefreshToken)
        || !jwtService.isRefreshToken(oldRefreshToken)) {
      throw new UnauthorizedException(ErrorCode.TOKEN_INVALID, ErrorMessages.REFRESH_TOKEN_INVALID);
    }

    if (tokenService.isTokenBlacklisted(oldRefreshToken)) {
      throw new UnauthorizedException(ErrorCode.TOKEN_REVOKED);
    }

    Long userId = tokenService.getUserIdFromRefreshToken(oldRefreshToken);
    if (userId == null) {
      throw new UnauthorizedException(
          ErrorCode.TOKEN_INVALID, ErrorMessages.REFRESH_TOKEN_NOT_RECOGNIZED);
    }

    User user =
        userService
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.USER_NOT_FOUND));

    // Revoke the caller's current access token so it can't outlive the rotation
    // (otherwise it stays valid for the ~15-minute access TTL after refresh).
    String oldAccessToken = AuthConstants.extractBearerToken(request);
    if (oldAccessToken != null) {
      tokenService.blacklistToken(oldAccessToken, jwtService.getRemainingTtl(oldAccessToken));
      tokenService.removeAccessToken(oldAccessToken);
    }

    String newAccessToken = jwtService.generateAccessToken(user);
    String newRefreshToken = jwtService.generateRefreshToken(user);
    tokenService.storeAccessToken(newAccessToken, user.getId());
    tokenService.rotateRefreshToken(oldRefreshToken, newRefreshToken, user.getId());
    AuthResponse authResponse =
        new AuthResponse(newAccessToken, newRefreshToken, UserResponse.from(user));
    return ResponseEntity.ok(DataResponse.of(authResponse));
  }

  @PostMapping("/logout")
  public ResponseEntity<Void> logout(
      HttpServletRequest request,
      @RequestBody(required = false) RefreshTokenRequest logoutRequest) {
    // Best-effort revocation: deleting Redis keys needs no signature check, so an
    // expired access token (or an empty body) still logs the caller out.
    String accessToken = AuthConstants.extractBearerToken(request);
    if (accessToken != null) {
      tokenService.blacklistToken(accessToken, jwtService.getRemainingTtl(accessToken));
      tokenService.removeAccessToken(accessToken);
    }
    if (logoutRequest != null && logoutRequest.refreshToken() != null) {
      tokenService.removeRefreshToken(logoutRequest.refreshToken());
    }
    return ResponseEntity.noContent().build();
  }
}
