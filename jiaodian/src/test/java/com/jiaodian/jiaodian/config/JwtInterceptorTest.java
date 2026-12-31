package com.jiaodian.jiaodian.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.jiaodian.jiaodian.util.JwtUtil;

class JwtInterceptorTest {
    private static final String SECRET = "test-secret-with-at-least-32-bytes";
    private final JwtUtil jwtUtil = new JwtUtil(SECRET);
    private final JwtInterceptor interceptor = new JwtInterceptor(jwtUtil);

    @Test
    void allowsAnonymousReadOnlyCatalogRequests() throws Exception {
        for (String path : new String[] {
                "/products", "/products/12", "/tools", "/tools/12",
                "/produce-categories", "/produce-categories/xiaomi-la", "/gallery-photos",
                "/notifications",
                "/uploads/news/image.png", "/uploads/catalog/image.png",
                "/uploads/videos/clip.mp4"
        }) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
            MockHttpServletResponse response = new MockHttpServletResponse();
            assertTrue(interceptor.preHandle(request, response, new Object()), path);
        }
    }

    @Test
    void stillRequiresAuthenticationForWrites() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/products");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(request, response, new Object()));
        org.junit.jupiter.api.Assertions.assertEquals(401, response.getStatus());
    }

    @Test
    void ignoresInvalidTokensForPublicReads() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/products");
        request.addHeader("Authorization", "Bearer invalid");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertTrue(interceptor.preHandle(request, response, new Object()));
        org.junit.jupiter.api.Assertions.assertEquals(200, response.getStatus());
    }

    @Test
    void refreshesTokenWhenLessThanFifteenDaysRemain() throws Exception {
        String shortLivedToken = JWT.create()
                .withClaim("userId", 7L)
                .withExpiresAt(new Date(System.currentTimeMillis() + 5L * 24 * 60 * 60 * 1000))
                .sign(Algorithm.HMAC256(SECRET));
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/products");
        request.addHeader("Authorization", "Bearer " + shortLivedToken);
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertTrue(interceptor.preHandle(request, response, new Object()));
        String refreshed = response.getHeader(JwtInterceptor.REFRESHED_TOKEN_HEADER);
        assertNotNull(refreshed);
        assertEquals(7L, jwtUtil.verify(refreshed));
    }

    @Test
    void keepsTokenWhenMoreThanFifteenDaysRemain() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/products");
        request.addHeader("Authorization", "Bearer " + jwtUtil.createToken(7L));
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertTrue(interceptor.preHandle(request, response, new Object()));
        assertNull(response.getHeader(JwtInterceptor.REFRESHED_TOKEN_HEADER));
    }
}
