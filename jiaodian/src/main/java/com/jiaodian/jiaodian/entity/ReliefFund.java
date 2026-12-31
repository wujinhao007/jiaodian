package com.jiaodian.jiaodian.entity;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 映射 relief_fund 表，记录合作社向农户发放的救助金。 */
@Data
@TableName("relief_fund")
public class ReliefFund {
    /** 数据库自增主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 关联农户主键，对应 user_id。 */
    private Long userId;
    /** 发放金额，元。 */
    private BigDecimal amount;
    /** 发放时间。 */
    private Date grantTime;
    /** 发放原因。 */
    private String reason;
    /** 经办人。 */
    private String operator;
    /** 备注。 */
    private String remark;
    /** 创建时间。 */
    private Date createTime;
    /** 更新时间。 */
    private Date updateTime;
}
