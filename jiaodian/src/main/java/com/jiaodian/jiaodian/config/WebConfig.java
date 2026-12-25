package com.jiaodian.jiaodian.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.jiaodian.jiaodian.util.JwtUtil;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 注册 JWT 鉴权拦截器；公开目录 GET 与登录注册无需令牌，写操作仍需认证。
     *
     * @param registry Spring MVC 提供的拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new JwtInterceptor(jwtUtil)) // 注册 JWT 拦截器
                .addPathPatterns("/**") // 拦截所有请求
                .excludePathPatterns("/auth/login", "/auth/register"); // 登录和注册接口无需认证
    }
}