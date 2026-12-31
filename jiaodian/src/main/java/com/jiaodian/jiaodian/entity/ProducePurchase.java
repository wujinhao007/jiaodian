package com.jiaodian.jiaodian.entity;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 映射 produce_purchase 表，记录合作社向农户收购农产品的流水。 */
@Data
@TableName("produce_purchase")
public class ProducePurchase {
    /** 数据库自增主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 关联农户主键，对应 user_id。 */
    private Long userId;
    /** 农产品品种名称。 */
    private String varietyName;
    /** 收购重量，单位公斤。 */
    private BigDecimal weight;
    /** 收购单价，元/公斤。 */
    private BigDecimal unitPrice;
    /** 收购总金额，等于重量乘以单价。 */
    private BigDecimal totalAmount;
    /** 收购发生时间。 */
    private Date purchaseTime;
    /** 经办人。 */
    private String operator;
    /** 备注。 */
    private String remark;
    /** 创建时间。 */
    private Date createTime;
    /** 更新时间。 */
    private Date updateTime;
}
