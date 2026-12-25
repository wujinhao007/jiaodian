package com.jiaodian.jiaodian.vo;

import com.jiaodian.jiaodian.entity.User;

import lombok.Data;

/**
 * 登录接口响应视图，组合服务端签发的 JWT 和登录用户资料。
 */
@Data
public class LoginResult {
    /** 客户端后续请求放入 Authorization: Bearer 头中的令牌。 */
    private String token;
    /** 登录成功的用户资料。 */
    private User user;
}
