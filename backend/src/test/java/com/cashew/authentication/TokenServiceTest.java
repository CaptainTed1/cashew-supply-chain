package com.cashew.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

  @Mock private RedisTemplate<String, Object> redisTemplate;

  @Mock private ValueOperations<String, Object> valueOperations;

  private final TokenProperties tokenProperties = new TokenProperties();
  private TokenService tokenService;

  @BeforeEach
  void setUp() {
    tokenService = new TokenService(redisTemplate, tokenProperties);
  }

  @Test
  void storeAccessToken_storesUnderAccessKeyWithAccessTtl() {
    when(redisTemplate.opsForValue()).thenReturn(valueOperations);

    tokenService.storeAccessToken("tok", 9L);

    verify(valueOperations).set("access_token:tok", "9", tokenProperties.getAccessTtl());
  }

  @Test
  void storeRefreshToken_storesUnderRefreshKeyWithRefreshTtl() {
    when(redisTemplate.opsForValue()).thenReturn(valueOperations);

    tokenService.storeRefreshToken("tok", 9L);

    verify(valueOperations).set("refresh_token:tok", "9", tokenProperties.getRefreshTtl());
  }

  @Test
  void getUserIdFromAccessToken_parsesStoredValue() {
    when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get("access_token:tok")).thenReturn("42");

    assertThat(tokenService.getUserIdFromAccessToken("tok")).isEqualTo(42L);
  }

  @Test
  void getUserIdFromAccessToken_returnsNullWhenAbsent() {
    when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get("access_token:missing")).thenReturn(null);

    assertThat(tokenService.getUserIdFromAccessToken("missing")).isNull();
  }

  @Test
  void getUserIdFromRefreshToken_parsesStoredValue() {
    when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    when(valueOperations.get("refresh_token:tok")).thenReturn("13");

    assertThat(tokenService.getUserIdFromRefreshToken("tok")).isEqualTo(13L);
  }

  @Test
  void blacklistToken_storesBlacklistMarkerWithProvidedTtl() {
    when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    Duration ttl = Duration.ofMinutes(5);

    tokenService.blacklistToken("tok", ttl);

    verify(valueOperations).set("blacklist:tok", "blacklisted", ttl);
  }

  @Test
  void blacklistToken_skipsWriteWhenTtlNonPositive() {
    tokenService.blacklistToken("tok", Duration.ZERO);

    verify(redisTemplate, never()).opsForValue();
  }

  @Test
  void isTokenBlacklisted_reflectsKeyPresence() {
    when(redisTemplate.hasKey("blacklist:tok")).thenReturn(true);

    assertThat(tokenService.isTokenBlacklisted("tok")).isTrue();
  }

  @Test
  void isTokenBlacklisted_falseWhenHasKeyReturnsNull() {
    when(redisTemplate.hasKey("blacklist:tok")).thenReturn(null);

    assertThat(tokenService.isTokenBlacklisted("tok")).isFalse();
  }

  @Test
  void rotateRefreshToken_capsTtlAtRemainingLifetime() {
    when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    // Old key has less time left than the full refresh TTL, so rotation must carry
    // the shorter remaining lifetime forward rather than resetting the countdown.
    long remainingSeconds = tokenProperties.getRefreshTtl().getSeconds() - 3600;
    when(redisTemplate.getExpire("refresh_token:old", TimeUnit.SECONDS))
        .thenReturn(remainingSeconds);

    tokenService.rotateRefreshToken("old", "new", 9L);

    verify(redisTemplate).delete("refresh_token:old");
    verify(valueOperations).set("refresh_token:new", "9", Duration.ofSeconds(remainingSeconds));
  }

  @Test
  void rotateRefreshToken_fallsBackToRefreshTtlWhenExpiryUnknown() {
    when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    when(redisTemplate.getExpire("refresh_token:old", TimeUnit.SECONDS)).thenReturn(null);

    tokenService.rotateRefreshToken("old", "new", 9L);

    verify(valueOperations).set("refresh_token:new", "9", tokenProperties.getRefreshTtl());
  }

  @Test
  void removeAccessToken_deletesAccessKey() {
    tokenService.removeAccessToken("tok");

    verify(redisTemplate).delete("access_token:tok");
  }

  @Test
  void removeRefreshToken_deletesRefreshKey() {
    tokenService.removeRefreshToken("tok");

    verify(redisTemplate).delete("refresh_token:tok");
  }
}
