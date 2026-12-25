package com.jiaodian.jiaodian.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.dto.NotificationRequest;
import com.jiaodian.jiaodian.entity.Notification;
import com.jiaodian.jiaodian.service.NotificationService;

/** 通知模块 HTTP 入口；只负责接收请求、调用 Service 和包装统一响应。 */
@RestController
public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    /**
     * 发布通知 API；从鉴权拦截器提供的请求属性读取用户 ID，由 Service 校验管理员权限并保存。
     *
     * @param userId 当前登录用户 ID
     * @param request 通知标题、内容和可选链接
     * @return 保存后的通知
     */
    @PostMapping("/notifications")
    public Result<Notification> create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody NotificationRequest request) {
        return Result.success(notificationService.create(userId, request));
    }

    /**
     * 查询通知 API；登录用户可查看全部通知，不在此处做管理员角色限制。
     *
     * @return 通知列表
     */
    @GetMapping("/notifications")
    public Result<List<Notification>> list() {
        return Result.success(notificationService.list());
    }
}
