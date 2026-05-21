package com.store.convenience.utils;

import com.store.convenience.dto.JwtUserDTO;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.io.Decoders;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.Date;
import java.util.Objects;

@Component
@RequiredArgsConstructor
@Slf4j
public class JWTHelper {

    private final RedisTemplate<String, String> redisTemplateDb;
    private final CookieHelper cookieHelper;

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration.access}")
    private long expirationAccess;

    @Value("${jwt.expiration.refresh}")
    private long expirationRefresh;

    private SecretKey keyParse;

    private static final String KEY_DEVICES_ID = "user_devices:";

    @PostConstruct
    public void init() {
        this.keyParse = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
    }

    // ── Token creation ────────────────────────────────────────────────────────

    public String createAccessToken(String role, int tokenVersion, String userId, String deviceId) {
        try {
            long now = System.currentTimeMillis();
            return Jwts.builder()
                    .setSubject(role)
                    .setIssuer(userId)
                    .setIssuedAt(new Date(now))
                    .setExpiration(new Date(now + expirationAccess))
                    .claim("tokenVersion", tokenVersion)
                    .claim("type", "access")
                    .claim("device", deviceId)
                    .signWith(keyParse)
                    .compact();
        } catch (Exception e) {
            throw new RuntimeException("Không thể tạo AccessToken");
        }
    }

    public String createRefreshToken(String role, String userId, String keyRefreshTokenRedis, int tokenVersion, String deviceId) {
        try {
            long now = System.currentTimeMillis();
            long exp = now + expirationRefresh;

            String refreshToken = Jwts.builder()
                    .setSubject(role)
                    .setIssuer(userId)
                    .setIssuedAt(new Date(now))
                    .setExpiration(new Date(exp))
                    .claim("tokenVersion", tokenVersion)
                    .claim("type", "refresh")
                    .claim("device", deviceId)
                    .signWith(keyParse)
                    .compact();

            redisTemplateDb.opsForValue().set(
                    keyRefreshTokenRedis + userId + ":" + deviceId,
                    refreshToken,
                    Duration.ofMillis(exp - now)
            );
            return refreshToken;
        } catch (Exception e) {
            throw new RuntimeException("Không thể tạo RefreshToken");
        }
    }

    // ── Token verification ────────────────────────────────────────────────────

    public JwtUserDTO verifyAccessToken(String accessToken, String keyVersionRedis, HttpServletResponse response) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(keyParse)
                    .build()
                    .parseClaimsJws(accessToken)
                    .getBody();

            String userId   = claims.getIssuer();
            String role     = claims.getSubject();
            String deviceId = claims.get("device", String.class);
            String type     = claims.get("type", String.class);

            if (!"access".equals(type)) {
                throw new JwtException("Token type không hợp lệ");
            }
            if (!checkDevicesIDToken(userId, deviceId)) {
                throw new JwtException("Device không hợp lệ");
            }

            Integer versionInToken = claims.get("tokenVersion", Integer.class);
            Integer versionInRedis = getTokenVersion(userId, keyVersionRedis);
            if (!Objects.equals(versionInToken, versionInRedis)) {
                throw new JwtException("Token đã bị thu hồi");
            }

            return JwtUserDTO.builder()
                    .userId(userId)
                    .role(role)
                    .tokenVersion(versionInRedis)
                    .deviceId(deviceId)
                    .build();

        } catch (ExpiredJwtException e) {
            // Chỉ báo hết hạn, KHÔNG xóa cookie — client tự gọi /api/auth/refresh
            throw new RuntimeException("Token đã hết hạn");
        } catch (JwtException e) {
            throw new RuntimeException("Token không hợp lệ");
        }
    }

    public JwtUserDTO verifyRefreshToken(String refreshToken, String keyRefreshTokenRedis, String keyVersionRedis, HttpServletResponse response) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(keyParse)
                    .build()
                    .parseSignedClaims(refreshToken)
                    .getBody();

            String userId   = claims.getIssuer();
            String role     = claims.getSubject();
            String deviceId = claims.get("device", String.class);
            String type     = claims.get("type", String.class);

            if (!"refresh".equals(type)) {
                throw new JwtException("Token type không hợp lệ");
            }
            if (!checkDevicesIDToken(userId, deviceId)) {
                throw new JwtException("Device không hợp lệ");
            }

            Integer versionInToken = claims.get("tokenVersion", Integer.class);
            Integer versionInRedis = getTokenVersion(userId, keyVersionRedis);
            if (!versionInToken.equals(versionInRedis)) {
                throw new JwtException("Token đã bị thu hồi");
            }

            String storedToken = getRefreshToken(userId, keyRefreshTokenRedis, deviceId);
            if (storedToken == null) {
                throw new JwtException("Refresh token không tồn tại trên Redis");
            }

            return JwtUserDTO.builder()
                    .userId(userId)
                    .role(role)
                    .tokenVersion(versionInToken)
                    .deviceId(deviceId)
                    .build();

        } catch (ExpiredJwtException e) {
            // Refresh token hết hạn → buộc đăng nhập lại
            String userId   = e.getClaims().getIssuer();
            String deviceId = e.getClaims().get("device", String.class);
            revokeAllTokens(userId, deviceId, keyRefreshTokenRedis, response);
            throw new RuntimeException("Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại");
        } catch (JwtException e) {
            throw new RuntimeException("Refresh token không hợp lệ");
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi xác thực refresh token");
        }
    }

    // ── Revocation ────────────────────────────────────────────────────────────

    public void revokeAllTokens(String userId, String deviceId, String keyRefreshTokenRedis, HttpServletResponse response) {
        redisTemplateDb.delete(keyRefreshTokenRedis + userId + ":" + deviceId);
        cookieHelper.clearRefreshTokenCookie(response);
        cookieHelper.clearAccessTokenCookie(response);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    public String getRefreshToken(String userId, String keyRefreshTokenRedis, String deviceId) {
        try {
            String key = keyRefreshTokenRedis + userId + ":" + deviceId;
            return Boolean.TRUE.equals(redisTemplateDb.hasKey(key))
                    ? redisTemplateDb.opsForValue().get(key)
                    : null;
        } catch (Exception e) {
            return null;
        }
    }

    public Integer getTokenVersion(String userId, String keyVersionRedis) {
        try {
            String key = keyVersionRedis + userId;
            return Boolean.TRUE.equals(redisTemplateDb.hasKey(key))
                    ? Integer.parseInt(Objects.requireNonNull(redisTemplateDb.opsForValue().get(key)))
                    : null;
        } catch (Exception e) {
            return null;
        }
    }

    public boolean checkDevicesIDToken(String userId, String deviceId) {
        try {
            Double score = redisTemplateDb.opsForZSet().score(KEY_DEVICES_ID + userId, deviceId);
            return score != null;
        } catch (Exception e) {
            return false;
        }
    }
}
