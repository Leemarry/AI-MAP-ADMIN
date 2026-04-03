package org.example.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * 提供 Token 的生成、解析、校验功能
 */
public class JwtUtil {

    private static final String SECRET_KEY = "sys-backend-jwt-secret-key-2024";
    private static final long ACCESS_TOKEN_EXPIRE = 7200; // 2小时
    private static final long REFRESH_TOKEN_EXPIRE = 604800; // 7天
    //用户的用户名
    private static final String USERNAME = "sys-backend" ;
    public static String generateAccessToken(Long userId, String username) {
        return generateToken(userId, username, ACCESS_TOKEN_EXPIRE);
    }

    public static String generateRefreshToken(Long userId, String username) {
        return generateToken(userId, username, REFRESH_TOKEN_EXPIRE);
    }

    private static String generateToken(Long userId, String username, long expireSeconds) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expireSeconds * 1000);

        Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);
        return JWT.create()
                .withClaim("userId", userId) // 添加自定义字段
                .withClaim("username", username) // 添加自定义字段
                .withIssuedAt(now) // 设置签发时间
                .withExpiresAt(expireDate) // 设置过期时间
                .withIssuer(USERNAME) // 设置签发者
                .sign(algorithm);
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
