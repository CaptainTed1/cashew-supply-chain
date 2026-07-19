package com.cashew.authentication;

import com.cashew.config.Env;
import com.cashew.user.Role;
import com.cashew.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import org.springframework.stereotype.Component;

@Component
public class JwtService {

  private static final String CLAIM_USERNAME = "username";
  private static final String CLAIM_ROLE = "role";
  private static final String CLAIM_TYPE = "type";
  private static final String TYPE_ACCESS = "access";
  private static final String TYPE_REFRESH = "refresh";

  private final Key secretKey = resolveSecretKey();
  private final JwtParser parser = Jwts.parserBuilder().setSigningKey(secretKey).build();
  private final TokenProperties tokenProperties;

  public JwtService(TokenProperties tokenProperties) {
    this.tokenProperties = tokenProperties;
  }

  public String generateAccessToken(User user) {
    return buildToken(user, TYPE_ACCESS, tokenProperties.getAccessTtl().toMillis());
  }

  public String generateRefreshToken(User user) {
    return buildToken(user, TYPE_REFRESH, tokenProperties.getRefreshTtl().toMillis());
  }

  private String buildToken(User user, String type, long ttlMillis) {
    Instant now = Instant.now();
    return Jwts.builder()
        .setSubject(user.getId().toString())
        .setIssuedAt(Date.from(now))
        .setExpiration(Date.from(now.plusMillis(ttlMillis)))
        .claim(CLAIM_USERNAME, user.getUsername())
        .claim(CLAIM_ROLE, user.getRole().name())
        .claim(CLAIM_TYPE, type)
        .signWith(secretKey)
        .compact();
  }

  public boolean validateToken(String token) {
    try {
      // jjwt's parser throws ExpiredJwtException before returning, so an
      // explicit expiry check here would be unreachable — a clean parse means valid.
      parse(token);
      return true;
    } catch (Exception ex) {
      return false;
    }
  }

  /**
   * Remaining lifetime of {@code token} from now until its expiry, or {@link Duration#ZERO} for an
   * expired/malformed/unparseable token. Feeds blacklist and rotation TTLs so revocation markers
   * never outlive the token.
   */
  public Duration getRemainingTtl(String token) {
    try {
      Instant expiration = parse(token).getExpiration().toInstant();
      Duration remaining = Duration.between(Instant.now(), expiration);
      return remaining.isNegative() ? Duration.ZERO : remaining;
    } catch (Exception ex) {
      return Duration.ZERO;
    }
  }

  public String getUserId(String token) {
    return parse(token).getSubject();
  }

  public String getRole(String token) {
    Object roleObj = parse(token).get(CLAIM_ROLE);
    return roleObj != null ? roleObj.toString() : Role.USER.name();
  }

  public boolean isRefreshToken(String token) {
    try {
      return TYPE_REFRESH.equals(parse(token).get(CLAIM_TYPE));
    } catch (Exception ex) {
      return false;
    }
  }

  private Claims parse(String token) {
    return parser.parseClaimsJws(token).getBody();
  }

  /**
   * Uses {@code CASHEW_JWT_SECRET} when configured (at least 32 characters, required by HS256) so
   * tokens stay valid across restarts and instances. Falls back to a per-process random key when it
   * is unset.
   */
  private static Key resolveSecretKey() {
    String secret = Env.find("CASHEW_JWT_SECRET");
    return secret == null
        ? Keys.secretKeyFor(SignatureAlgorithm.HS256)
        : Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }
}
