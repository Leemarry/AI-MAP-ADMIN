package org.example.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * JWT 工具类
 * 提供 Token 的生成、解析、校验功能
 */
@Component
public class JwtUtil {

    private static final String SECRET_KEY = "sys-backend-jwt-secret-key-2024";

    private static final String ISSUER = "sys-backend";

    /**
     * 业务 Token 过期时间：2小时（单位：秒）
     */
    private static long BUSINESS_TOKEN_EXPIRE_SECONDS;

    /**
     * SSO 会话 Token 过期时间：7天（单位：秒）
     */
    private static long SSO_SESSION_TOKEN_EXPIRE_SECONDS;

    @Value("${sso.token.business-token-expire-seconds:7200}")
    public void setBusinessTokenExpireSeconds(long expireSeconds) {
        BUSINESS_TOKEN_EXPIRE_SECONDS = expireSeconds;
    }

    @Value("${sso.token.sso-session-token-expire-seconds:604800}")
    public void setSsoSessionTokenExpireSeconds(long expireSeconds) {
        SSO_SESSION_TOKEN_EXPIRE_SECONDS = expireSeconds;
    }

    public static String generateBusinessToken(Long userId, String username, Long companyId) {
        return generateToken(userId, username, companyId, BUSINESS_TOKEN_EXPIRE_SECONDS);
    }

    public static String generateSsoSessionToken(Long userId, String username, Long companyId) {
        return generateToken(userId, username, companyId, SSO_SESSION_TOKEN_EXPIRE_SECONDS);
    }

    private static String generateToken(Long userId, String username, Long companyId, long expireSeconds) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expireSeconds * 1000);

        Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);
        JWTCreator.Builder builder = JWT.create()
                .withClaim("userId", userId)
                .withClaim("username", username)
                .withIssuedAt(now)
                .withExpiresAt(expireDate)
                .withIssuer(ISSUER);
        if (companyId != null) {
            builder.withClaim("companyId", companyId);
        }
        return builder.sign(algorithm);
    }

    public static DecodedJWT parseToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);
            return JWT.require(algorithm).build().verify(token);
        } catch (TokenExpiredException e) {
            throw new RuntimeException("Token 已过期", e);
        } catch (Exception e) {
            throw new RuntimeException("Token 无效", e);
        }
    }

    public static Long getUserId(String token) {
        DecodedJWT decoded = parseToken(token);
        return decoded.getClaim("userId").asLong();
    }

    public static String getUsername(String token) {
        DecodedJWT decoded = parseToken(token);
        return decoded.getClaim("username").asString();
    }

    public static Long getCompanyId(String token) {
        DecodedJWT decoded = parseToken(token);
        Claim claim = decoded.getClaim("companyId");
        if (claim == null || claim.isNull()) {
            return null;
        }
        return claim.asLong();
    }

    public static boolean isTokenExpired(String token) {
        try {
            DecodedJWT decoded = parseToken(token);
            return decoded.getExpiresAt().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    public static boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
