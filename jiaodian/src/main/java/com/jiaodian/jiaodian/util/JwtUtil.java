package com.jiaodian.jiaodian.util;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 封装系统 JWT 的创建与验证，供登录服务和请求拦截器复用。 */
@Component
public class JwtUtil {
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
                .withExpiresAt(new Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L))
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
}