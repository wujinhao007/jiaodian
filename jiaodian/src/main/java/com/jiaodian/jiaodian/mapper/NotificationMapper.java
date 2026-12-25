package com.jiaodian.jiaodian.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.Notification;

/**
 * notifications 表的数据访问接口；CRUD 由 MyBatis-Plus 的 BaseMapper 实现提供。
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
}
