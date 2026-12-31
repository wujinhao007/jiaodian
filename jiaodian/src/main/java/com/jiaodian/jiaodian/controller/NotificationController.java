package com.jiaodian.jiaodian.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.dto.NotificationRequest;
import com.jiaodian.jiaodian.entity.Notification;
import com.jiaodian.jiaodian.service.NotificationService;

/** 分类新闻 HTTP 入口；只负责接收请求、调用 Service 和包装统一响应。 */
@RestController
public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    /**
     * 发布通知 API；从鉴权拦截器提供的请求属性读取用户 ID，由 Service 校验管理员权限并保存。
     *
     * @param userId 当前登录用户 ID
     * @param request 新闻标题、内容、分类和可选链接
     * @return 保存后的通知
     */
    @PostMapping("/notifications")
    public Result<Notification> create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody NotificationRequest request) {
        return Result.success(notificationService.create(userId, request));
    }

    @PostMapping(value = "/notifications/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<String> uploadImage(
            @RequestAttribute("userId") Long userId,
            @RequestPart("file") MultipartFile file) {
        return Result.success(notificationService.uploadImage(userId, file));
    }

    @PostMapping(value = "/notifications/videos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<String> uploadVideo(
            @RequestAttribute("userId") Long userId,
            @RequestPart("file") MultipartFile file) {
        return Result.success(notificationService.uploadVideo(userId, file));
    }

    @PutMapping("/notifications/{id}")
    public Result<Notification> update(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody NotificationRequest request) {
        return Result.success(notificationService.update(userId, id, request));
    }

    @DeleteMapping("/notifications/{id}")
    public Result<Integer> delete(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(notificationService.delete(userId, id));
    }

    /**
     * 查询新闻 API；可选按分类过滤，未指定分类时返回全部新闻。
     *
     * @param category 可选分类 COMPANY 或 INDUSTRY
     * @return 通知列表
     */
    @GetMapping("/notifications")
    public Result<List<Notification>> list(
            @RequestParam(required = false) String category) {
        return Result.success(notificationService.list(category));
    }
}
