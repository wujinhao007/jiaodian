package com.jiaodian.jiaodian.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.jiaodian.jiaodian.util.JwtUtil;

class JwtInterceptorTest {
    private final JwtInterceptor interceptor =
            new JwtInterceptor(new JwtUtil("test-secret-with-at-least-32-bytes"));

    @Test
    void allowsAnonymousReadOnlyCatalogRequests() throws Exception {
        for (String path : new String[] {
                "/products", "/products/12", "/tools", "/tools/12",
                "/produce-categories", "/produce-categories/xiaomi-la", "/gallery-photos",
                "/notifications",
                "/uploads/news/image.png", "/uploads/catalog/image.png"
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
}
