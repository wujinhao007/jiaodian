package com.jiaodian.jiaodian.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.dto.LoginRequest;
import com.jiaodian.jiaodian.dto.ProfileRequest;
import com.jiaodian.jiaodian.dto.RegisterRequest;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.service.UserService;
import com.jiaodian.jiaodian.vo.LoginResult;

/** 用户与认证模块 HTTP 入口；所有业务规则由 UserService 执行。 */
@RestController
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 查询用户列表 API；委托 UserService 获取数据并包装成统一响应。
     *
     * @param userId 当前登录用户 ID
     * @return 用户列表
     */
    @GetMapping("/users")
    public Result<List<User>> list(@RequestAttribute("userId") Long userId) {
        return Result.success(userService.list(userId));
    }

    /**
     * 注册 API；无需预先登录，由 Service 检查用户名、加密密码并保存用户。
     *
     * @param request 注册用户名和密码；角色由服务端指定
     * @return 已保存的用户资料
     */
    @PostMapping("/auth/register")
    public Result<User> create(@Valid @RequestBody RegisterRequest request) {
        User saved = userService.register(request);
        return Result.success(saved);
    }

    /**
     * 按 ID 查询用户详情；不存在时由 Service 抛出业务异常。
     *
     * @param userId 当前登录用户 ID
     * @param id 路径中的用户 ID
     * @return 对应用户
     */
    @GetMapping("/users/{id}")
    public Result<User> getOne(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(userService.getById(userId, id));
    }

    /**
     * 按 ID 删除用户记录。
     *
     * @param userId 当前登录用户 ID
     * @param id 路径中的用户 ID
     * @return 数据库受影响的行数
     */
    @DeleteMapping("/users/{id}")
    public Result<Integer> delete(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(userService.delete(userId, id));
    }

    /**
     * 管理员更新指定用户资料；路径 ID 决定目标用户，Service 仅写入允许修改的字段。
     *
     * @param userId 当前登录用户 ID
     * @param id 路径中的目标用户 ID
     * @param user 请求体中的待更新资料
     * @return 更新后的用户对象
     */
    @PutMapping("/users/{id}")
    public Result<User> update(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ProfileRequest request) {
        return Result.success(userService.update(userId, id, request));
    }

    /**
     * 更新当前登录用户的个人资料；仅由 Service 写入允许修改的资料字段。
     *
     * @param userId 当前登录用户 ID
     * @param request 姓名、电话和地址
     * @return 更新后的用户资料
     */
    @PutMapping("/users/me")
    public Result<User> updateProfile(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody ProfileRequest request) {
        return Result.success(userService.updateProfile(userId, request));
    }

    /**
     * 登录 API；校验用户名和密码后返回 JWT 与用户资料。
     *
     * @param request 请求体中的用户名和明文密码
     * @return 登录令牌及登录用户信息
     */
    @PostMapping("/auth/login")
    public Result<LoginResult> login(@Valid @RequestBody LoginRequest request) {
        LoginResult lr = userService.login(request);
        return Result.success(lr);
    }

    /**
     * 查询当前会话的用户 ID；userId 由 JWT 拦截器验证后写入请求属性。
     *
     * @param userId 当前登录用户 ID
     * @return 当前用户 ID
     */
    @GetMapping("/me")
    public Result<Long> getMe(@RequestAttribute("userId") Long userId) {
        return Result.success(userId);
    }

}
