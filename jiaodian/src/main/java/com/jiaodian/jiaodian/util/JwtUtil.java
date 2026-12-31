package com.jiaodian.jiaodian.util;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 封装系统 JWT 的创建与验证，供登录服务和请求拦截器复用。 */
@Component
public class JwtUtil {
    /** 令牌有效期，30 天。 */
    private static final long TOKEN_TTL_MILLIS = 30L * 24 * 60 * 60 * 1000;

    private final Algorithm algorithm;

    public JwtUtil(@Value("${jiaodian.jwt.secret:}") String secret) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("jiaodian.jwt.secret must contain at least 32 UTF-8 bytes");
        }
        this.algorithm = Algorithm.HMAC256(secret);
    }

    public String createToken(Long userId) {
        return JWT.create()
                .withClaim("userId", userId)
                .withExpiresAt(new Date(System.currentTimeMillis() + TOKEN_TTL_MILLIS))
                .sign(algorithm);
    }

    public Long verify(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            DecodedJWT jwt = JWT.require(algorithm)
                    .build()
                    .verify(token);
            return jwt.getClaim("userId").asLong();
        } catch (JWTVerificationException e) {
            return null;
        }
    }

    /**
     * 读取令牌的剩余有效毫秒数，用于拦截器判断是否需要提前续期。
     *
     * @param token 已通过验证的令牌
     * @return 剩余有效毫秒数；无法解析或没有过期时间时返回 0
     */
    public long getRemainingMillis(String token) {
        try {
            Date expiresAt = JWT.decode(token).getExpiresAt();
            return expiresAt == null ? 0 : expiresAt.getTime() - System.currentTimeMillis();
        } catch (JWTDecodeException e) {
            return 0;
        }
    }
}