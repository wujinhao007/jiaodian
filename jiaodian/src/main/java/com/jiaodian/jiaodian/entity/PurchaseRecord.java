package com.jiaodian.jiaodian.entity;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 映射 purchase_records 表，记录农作物的收购收入。 */
@Data
@TableName("purchase_records")
public class PurchaseRecord {
    /** 数据库自增主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 记录所属用户主键，对应 user_id。 */
    private Long userId;
    /** 农作物名称，例如小米辣。 */
    private String cropName;
    /** 收购数量。 */
    private BigDecimal quantity;
    /** 计量单位，默认千克。 */
    private String unit;
    /** 收购所得金额。 */
    private BigDecimal amount;
    /** 收购时间。 */
    private Date purchaseTime;
    /** 备注信息。 */
    private String remark;
    /** 记录创建时间。 */
    private Date createTime;
}
