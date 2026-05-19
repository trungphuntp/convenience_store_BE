package com.store.convenience.utils;


import com.store.convenience.dto.JwtUserDTO;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.io.Decoders;

import javax.crypto.SecretKey;
import java.util.Objects;

@Component
@RequiredArgsConstructor
@Slf4j
public class JWTHelper {

    @Autowired
    @Qualifier("redisTemplate")
    private final RedisTemplate<String, String> redisTemplateDb;

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration.access}")
    private long expirationTime;

    @Value("${jwt.expiration.refresh}")
    private long expirationRefresh;


    private SecretKey keyParse;


    /***
     * Key redis note
     */
    //    user_devices:{userId} = [các giá trị devices]
    private final String keyDevicesId = "user_devices:";
    private final CookieHelper cookieHelper;

    @PostConstruct
    public void init() {
        this.keyParse = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
    }



    public void remoteAllTokens(String userId, String deviceId, String keyRefreshTokenRedis, HttpServletResponse response) {
//        xóa redis của refresh token
        redisTemplateDb.delete(keyRefreshTokenRedis+userId+":"+deviceId);
        cookieHelper.clearRefreshTokenCookie(response);
        cookieHelper.clearAccessTokenCookie(response);

    }

    public JwtUserDTO verifyAccessToken(String accessToken, String keyVersionRedis, HttpServletResponse response) {
        String userId = "";
        String deviceId = "";
        try{
            Jws<Claims> tokenValidate = Jwts.parser()
                    .verifyWith(keyParse)
                    .build()
                    .parseClaimsJws(accessToken);

            Claims claims = tokenValidate.getBody();
            userId = claims.getIssuer();
            String role = claims.getSubject();

//          Kiểm tra type
            String type = claims.get("type", String.class);
            if (!"access".equals(type)) {
                throw new JwtException("Type is not valid!");
            }


//          Kiểm tra device trong token có khớp không
            deviceId = claims.get("device", String.class);
            if (!checkDevicesIDToken(userId, deviceId)) {
                throw new JwtException("Devices is not valid");
            }

//          Kiểm tra versionToken
            Integer tokenVersionInToken = claims.get("tokenVersion", Integer.class);
            Integer tokenVersionInDb = getTokenVersion(userId, keyVersionRedis);
            if (!Objects.equals(tokenVersionInToken, tokenVersionInDb)) {
                throw new JwtException("Token revoked");
            }

            return JwtUserDTO.builder()
                    .userId(userId)
                    .role(role)
                    .tokenVersion(tokenVersionInDb)
                    .deviceId(deviceId)
                    .build();
        }catch (ExpiredJwtException e){
            remoteAllTokens(userId,deviceId, keyVersionRedis,response);
            throw new RuntimeException("Token đã hết hạn!!");
        }
        catch (JwtException e) {
            remoteAllTokens(userId,deviceId, keyVersionRedis,response);
            throw new RuntimeException("Token truyền vào không được hỗ trợ");
        }
    }

    public Integer getTokenVersion(String userId,String keyVersionRedis) {
        try{
            if(redisTemplateDb.hasKey(keyVersionRedis+userId)){
                return Integer.parseInt(Objects.requireNonNull(redisTemplateDb.opsForValue().get(keyVersionRedis+userId)));
            }
            return null;
        }catch (Exception e){
            return null;
        }
    }

    public boolean checkDevicesIDToken(String userId, String devicesId) {
        try {
            Double score = redisTemplateDb.opsForZSet().score(keyDevicesId + userId, devicesId);
            return score != null;
        } catch (Exception e) {
            log.error("Error checking device ID for userId: {}, devicesId: {}", userId, devicesId, e);
            return false;
        }
    }
}

