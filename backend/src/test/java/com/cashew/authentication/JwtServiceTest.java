package com.cashew.authentication;

import static org.assertj.core.api.Assertions.assertThat;

import com.cashew.user.Role;
import com.cashew.user.User;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

  private JwtService jwtService;

  @BeforeEach
  void setUp() {
    jwtService = new JwtService(new TokenProperties());
  }

  private static User userWithId(long id) {
    User user = new User("alice", "pw", "Alice A", "alice@example.com");
    user.setId(id);
    return user;
  }

  @Test
  void generateAccessToken_isValidAndCarriesClaims() {
    String token = jwtService.generateAccessToken(userWithId(7L));

    assertThat(jwtService.validateToken(token)).isTrue();
    assertThat(jwtService.getUserId(token)).isEqualTo("7");
    assertThat(jwtService.getRole(token)).isEqualTo("USER");
    assertThat(jwtService.isRefreshToken(token)).isFalse();
  }

  @Test
  void generateRefreshToken_isMarkedAsRefresh() {
    String token = jwtService.generateRefreshToken(userWithId(7L));

    assertThat(jwtService.validateToken(token)).isTrue();
    assertThat(jwtService.isRefreshToken(token)).isTrue();
  }

  @Test
  void getRole_reflectsUsersRoleClaim() {
    User admin = userWithId(7L);
    admin.setRole(Role.ADMIN);

    String token = jwtService.generateAccessToken(admin);

    assertThat(jwtService.getRole(token)).isEqualTo("ADMIN");
  }

  @Test
  void validateToken_falseForMalformedToken() {
    assertThat(jwtService.validateToken("not.a.jwt")).isFalse();
  }

  @Test
  void validateToken_falseForTokenSignedWithAnotherKey() {
    // Each JwtService instance generates its own signing key, so a token
    // minted elsewhere must fail signature validation here.
    JwtService otherService = new JwtService(new TokenProperties());
    String foreignToken = otherService.generateAccessToken(userWithId(1L));

    assertThat(jwtService.validateToken(foreignToken)).isFalse();
  }

  @Test
  void isRefreshToken_falseForMalformedToken() {
    assertThat(jwtService.isRefreshToken("garbage")).isFalse();
  }

  @Test
  void getRemainingTtl_positiveForFreshToken() {
    String token = jwtService.generateAccessToken(userWithId(7L));

    Duration remaining = jwtService.getRemainingTtl(token);

    assertThat(remaining).isPositive();
    assertThat(remaining).isLessThanOrEqualTo(new TokenProperties().getAccessTtl());
  }

  @Test
  void getRemainingTtl_zeroForGarbageToken() {
    assertThat(jwtService.getRemainingTtl("not.a.jwt")).isEqualTo(Duration.ZERO);
  }
}
