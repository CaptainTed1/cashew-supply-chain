package com.cashew.authentication;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

  private final RedisTemplate<String, Object> redisTemplate;
  private final TokenProperties tokenProperties;
  private static final String ACCESS_TOKEN_PREFIX = "access_token:";
  private static final String REFRESH_TOKEN_PREFIX = "refresh_token:";
  private static final String BLACKLIST_PREFIX = "blacklist:";

  public TokenService(
      RedisTemplate<String, Object> redisTemplate, TokenProperties tokenProperties) {
    this.redisTemplate = redisTemplate;
    this.tokenProperties = tokenProperties;
  }

  public void storeAccessToken(String token, Long userId) {
    String key = ACCESS_TOKEN_PREFIX + token;
    redisTemplate.opsForValue().set(key, userId.toString(), tokenProperties.getAccessTtl());
  }

  public void storeRefreshToken(String token, Long userId) {
    String key = REFRESH_TOKEN_PREFIX + token;
    redisTemplate.opsForValue().set(key, userId.toString(), tokenProperties.getRefreshTtl());
  }

  public Long getUserIdFromAccessToken(String token) {
    String key = ACCESS_TOKEN_PREFIX + token;
    Object value = redisTemplate.opsForValue().get(key);
    return value != null ? Long.parseLong(value.toString()) : null;
  }

  public Long getUserIdFromRefreshToken(String token) {
    String key = REFRESH_TOKEN_PREFIX + token;
    Object value = redisTemplate.opsForValue().get(key);
    return value != null ? Long.parseLong(value.toString()) : null;
  }

  /**
   * Blacklists {@code token} for exactly its remaining lifetime, so the marker expires together
   * with the token instead of lingering for the 30-day refresh TTL. A non-positive {@code ttl}
   * (already expired) is a no-op.
   */
  public void blacklistToken(String token, Duration ttl) {
    if (ttl == null || ttl.isZero() || ttl.isNegative()) {
      return;
    }
    String key = BLACKLIST_PREFIX + token;
    redisTemplate.opsForValue().set(key, "blacklisted", ttl);
  }

  public boolean isTokenBlacklisted(String token) {
    String key = BLACKLIST_PREFIX + token;
    return Boolean.TRUE.equals(redisTemplate.hasKey(key));
  }

  /**
   * Rotates a refresh token in Redis while preserving the original session's absolute expiry: the
   * new key inherits the old key's remaining TTL (capped at the configured refresh TTL) rather than
   * resetting the 30-day countdown.
   *
   * <p>Redis presence is authoritative — the auth filter checks Redis, not the JWT {@code exp}
   * claim — so the new JWT's longer {@code exp} is harmless; this key's TTL is what actually bounds
   * the session.
   */
  public void rotateRefreshToken(String oldToken, String newToken, Long userId) {
    Long remainingSeconds =
        redisTemplate.getExpire(REFRESH_TOKEN_PREFIX + oldToken, TimeUnit.SECONDS);
    Duration refreshTtl = tokenProperties.getRefreshTtl();
    Duration ttl =
        (remainingSeconds != null && remainingSeconds > 0)
            ? Duration.ofSeconds(Math.min(remainingSeconds, refreshTtl.getSeconds()))
            : refreshTtl;

    redisTemplate.delete(REFRESH_TOKEN_PREFIX + oldToken);
    redisTemplate.opsForValue().set(REFRESH_TOKEN_PREFIX + newToken, userId.toString(), ttl);
  }

  public void removeAccessToken(String token) {
    String key = ACCESS_TOKEN_PREFIX + token;
    redisTemplate.delete(key);
  }

  public void removeRefreshToken(String token) {
    String key = REFRESH_TOKEN_PREFIX + token;
    redisTemplate.delete(key);
  }
}
