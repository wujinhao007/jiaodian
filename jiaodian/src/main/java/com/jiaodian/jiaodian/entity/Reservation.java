package com.jiaodian.jiaodian.entity;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 映射 reservations 表，保存用户的农资预定和审核信息。 */
@Data
@TableName("reservations")
public class Reservation {
    /** 数据库自增主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 提交预定的用户主键，对应 user_id。 */
    private Long userId;
    /** 被预定农资的主键，对应 product_id。 */
    private Long productId;
    /** 预定数量。 */
    private Integer quantity;
    /** 下单时的农资单价快照，记账本按此金额统计历史账单。 */
    private BigDecimal unitPrice;
    /** 预定提交时间。 */
    private Date createTime;
    /** 审批状态；新建预定时为 PENDING。 */
    private String status;
    private Long reviewerId;
    private String reviewComment;
    private Date reviewTime;
    /** 管理员是否已将这笔预定标记为已完成。 */
    private Boolean completed;
}
