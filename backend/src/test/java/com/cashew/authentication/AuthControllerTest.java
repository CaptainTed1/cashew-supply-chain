package com.cashew.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.cashew.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

  @Mock private UserService userService;

  @Mock private JwtService jwtService;

  @Mock private TokenService tokenService;

  @Mock private HttpServletRequest request;

  @org.mockito.InjectMocks private AuthController authController;

  @Test
  void logout_bodylessAndHeaderless_returns204WithoutRevocation() {
    when(request.getHeader(AuthConstants.AUTHORIZATION_HEADER)).thenReturn(null);

    ResponseEntity<Void> response = authController.logout(request, null);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    verifyNoInteractions(tokenService);
  }

  @Test
  void logout_withHeaderAndBody_revokesBothCredentials() {
    when(request.getHeader(AuthConstants.AUTHORIZATION_HEADER)).thenReturn("Bearer access-tok");
    Duration ttl = Duration.ofMinutes(5);
    when(jwtService.getRemainingTtl("access-tok")).thenReturn(ttl);

    ResponseEntity<Void> response =
        authController.logout(request, new RefreshTokenRequest("refresh-tok"));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    verify(tokenService).blacklistToken("access-tok", ttl);
    verify(tokenService).removeAccessToken("access-tok");
    verify(tokenService).removeRefreshToken("refresh-tok");
  }
}
