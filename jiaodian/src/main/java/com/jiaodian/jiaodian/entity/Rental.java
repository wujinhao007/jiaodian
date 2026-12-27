package com.jiaodian.jiaodian.entity;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 映射 rentals 表，记录用户对农具的租借申请和审批状态。 */
@Data
@TableName("rentals")
public class Rental {
    /** 数据库自增主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 发起租借的用户主键，对应 user_id。 */
    private Long userId;
    /** 被租借农具主键，对应 tool_id。 */
    private Long toolId;
    /** 租借数量。 */
    private Integer quantity;
    /** 下单时的农具租金单价快照，记账本按此金额统计历史账单。 */
    private BigDecimal unitPrice;
    /** 租借开始时间。 */
    private Date startTime;
    /** 计划归还时间。 */
    private Date endTime;
    /** 申请创建时间。 */
    private Date createTime;
    /** 审批状态，创建时设置为 PENDING。 */
    private String status;
    private Long reviewerId;
    private String reviewComment;
    private Date reviewTime;
    /** 管理员是否已将这笔租借标记为已完成。 */
    private Boolean completed;
}
