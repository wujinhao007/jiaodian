package com.jiaodian.jiaodian.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.NotificationRequest;
import com.jiaodian.jiaodian.entity.Notification;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.NotificationMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;

/** 通知模块业务层；发布操作限管理员，通知读取不做角色限制。 */
@Service
public class NotificationService {
    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 发布通知的业务入口；管理员验证通过后将请求字段和当前时间写入 notifications 表。
     *
     * @param userId 发起操作的登录用户 ID，用于管理员鉴权
     * @param req 通知标题、正文和可选链接
     * @return 插入数据库后的通知对象
     */
    public Notification create(Long userId, NotificationRequest req) {
        requireAdmin(userId);

        Notification notification = new Notification();
        notification.setTitle(req.getTitle());
        notification.setContent(req.getContent());
        notification.setLink(req.getLink());
        notification.setCreateTime(new Date());
        notificationMapper.insert(notification);
        return notification;
    }

    /**
     * 获取通知中心数据；此读取操作不检查管理员角色。
     *
     * @return 数据库中的全部通知
     */
    public List<Notification> list() {
        return notificationMapper.selectList(null);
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
            throw new BusinessException(403, "无权发布通知");
        }
    }
}
