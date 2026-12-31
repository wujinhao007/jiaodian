package com.jiaodian.jiaodian.service;

import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.NotificationRequest;
import com.jiaodian.jiaodian.entity.Notification;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.NotificationMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;

/** 新闻业务层；发布操作限管理员，新闻读取不做角色限制。 */
@Service
public class NotificationService {
    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ImageStorageService imageStorageService;
    @Autowired
    private VideoStorageService videoStorageService;

    /**
     * 发布分类新闻；管理员验证通过后将请求字段和当前时间写入 notifications 表。
     *
     * @param userId 发起操作的登录用户 ID，用于管理员鉴权
     * @param req 新闻标题、正文、分类和可选链接
     * @return 插入数据库后的新闻对象
     */
    public Notification create(Long userId, NotificationRequest req) {
        requireAdmin(userId);
        String category = normalizeCategory(req.getCategory());

        Notification notification = new Notification();
        notification.setTitle(req.getTitle());
        notification.setContent(req.getContent());
        notification.setCategory(category);
        notification.setLink(req.getLink());
        notification.setVideo(trimToNull(req.getVideo()));
        notification.setCreateTime(new Date());
        notificationMapper.insert(notification);
        return notification;
    }

    public Notification update(Long userId, Long id, NotificationRequest req) {
        requireAdmin(userId);
        Notification notification = notificationMapper.selectById(id);
        if (notification == null) {
            throw new BusinessException(404, "新闻不存在");
        }

        notification.setTitle(req.getTitle());
        notification.setContent(req.getContent());
        notification.setCategory(normalizeCategory(req.getCategory()));
        notification.setLink(req.getLink());
        notification.setVideo(trimToNull(req.getVideo()));
        notificationMapper.updateById(notification);
        return notification;
    }

    public int delete(Long userId, Long id) {
        requireAdmin(userId);
        if (notificationMapper.selectById(id) == null) {
            throw new BusinessException(404, "新闻不存在");
        }
        int deleted = notificationMapper.deleteById(id);
        if (deleted == 0) {
            throw new BusinessException(404, "新闻不存在");
        }
        return deleted;
    }

    /**
     * 获取新闻列表，可按分类筛选；读取操作不检查管理员角色。
     *
     * @return 数据库中的新闻
     */
    public List<Notification> list(String category) {
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        if (category != null) {
            wrapper.eq("category", normalizeCategory(category));
        }
        wrapper.orderByDesc("create_time");
        return notificationMapper.selectList(wrapper);
    }

    public String uploadImage(Long userId, MultipartFile image) {
        requireAdmin(userId);
        return imageStorageService.storeNewsImage(image);
    }

    /**
     * 上传新闻视频，供管理员在发布或编辑通知时附加。
     *
     * @param userId 当前登录管理员 ID
     * @param video 上传的视频文件
     * @return 视频的站内访问地址
     */
    public String uploadVideo(Long userId, MultipartFile video) {
        requireAdmin(userId);
        return videoStorageService.storeVideo(video);
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private String normalizeCategory(String category) {
        String normalized = category == null ? "" : category.trim().toUpperCase(Locale.ROOT);
        if (!"COMPANY".equals(normalized) && !"INDUSTRY".equals(normalized)) {
            throw new BusinessException(400, "新闻分类无效");
        }
        return normalized;
    }

    /**
     * 检查调用者是否为管理员，供发布通知等受限业务复用。
     *
     * @param userId 待检查的登录用户 ID
     * @throws BusinessException 用户不存在或角色不是 ADMIN 时抛出 403
     */
    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "无权管理新闻");
        }
    }
}
