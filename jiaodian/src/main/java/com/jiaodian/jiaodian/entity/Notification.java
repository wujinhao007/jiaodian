package com.jiaodian.jiaodian.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 映射 notifications 表的一条系统通知记录。 */
@Data
@TableName("notifications")
public class Notification {
    /** 数据库自增主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 通知标题。 */
    private String title;
    /** 通知正文。 */
    private String content;
    /** 新闻分类：COMPANY 或 INDUSTRY。 */
    private String category;
    /** 通知关联链接，可为空。 */
    private String link;
    /** 通知附带的视频地址，可为空。 */
    private String video;
    /** 通知创建时间，对应 create_time 列。 */
    private Date createTime;
}
