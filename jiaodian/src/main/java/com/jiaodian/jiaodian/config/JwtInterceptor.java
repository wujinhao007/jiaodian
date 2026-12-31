package com.jiaodian.jiaodian.config;

import java.io.IOException;

import org.springframework.web.servlet.HandlerInterceptor;

import com.jiaodian.jiaodian.util.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 在 MVC 请求进入 Controller 前验证 Bearer JWT，并将令牌中的用户 ID 放入请求属性。
 */
public class JwtInterceptor implements HandlerInterceptor {
    /** 剩余有效期不足 15 天时，为本次请求签发新的 30 天令牌。 */
    private static final long RENEW_THRESHOLD_MILLIS = 15L * 24 * 60 * 60 * 1000;
    /** 响应头名称，前端读取后替换本地保存的旧令牌。 */
    public static final String REFRESHED_TOKEN_HEADER = "X-Refreshed-Token";

    private final JwtUtil jwtUtil;

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * 拦截器鉴权入口；缺少或无效令牌时直接返回 401，否则放行请求。
     *
     * @param request 当前 HTTP 请求
     * @param response 当前 HTTP 响应，用于写入未登录错误
     * @param handler Spring MVC 将要调用的处理器
     * @return true 表示继续执行，false 表示请求已被拦截
     * @throws IOException 响应体写入失败时抛出
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if (isPublicRead(request)) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"data\":null,\"message\":\"未登录\"}");
            return false;
        }
        String token = header.substring(7);
        Long userId = jwtUtil.verify(token);
        if (userId == null) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"data\":null,\"message\":\"未登录\"}");
            return false;
        }

        request.setAttribute("userId", userId);
        if (jwtUtil.getRemainingMillis(token) < RENEW_THRESHOLD_MILLIS) {
            response.setHeader(REFRESHED_TOKEN_HEADER, jwtUtil.createToken(userId));
        }
        return true;
    }

    private boolean isPublicRead(HttpServletRequest request) {
        if (!"GET".equals(request.getMethod())) {
            return false;
        }
        String path = request.getRequestURI();
        return "/products".equals(path)
                || path.matches("/products/\\d+")
                || "/tools".equals(path)
                || path.matches("/tools/\\d+")
                || "/produce-categories".equals(path)
                || "/gallery-photos".equals(path)
                || path.matches("/produce-categories/[^/]+")
                || path.matches("/produce-categories/[^/]+/varieties")
                || path.matches("/produce-varieties/\\d+")
                || "/notifications".equals(path)
                || path.startsWith("/uploads/news/")
                || path.startsWith("/uploads/catalog/")
                || path.startsWith("/uploads/videos/");
    }
}

