package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

/** 农产品收购记录列表条目，含农户姓名与电话。 */
@Data
public class ProducePurchaseVO {
    /** 记录主键。 */
    private Long id;
    /** 农户主键。 */
    private Long userId;
    /** 农户姓名。 */
    private String farmerName;
    /** 农户电话。 */
    private String farmerPhone;
    /** 品种名称。 */
    private String varietyName;
    /** 收购重量。 */
    private BigDecimal weight;
    /** 收购单价。 */
    private BigDecimal unitPrice;
    /** 收购总金额。 */
    private BigDecimal totalAmount;
    /** 收购发生时间。 */
    private Date purchaseTime;
    /** 经办人。 */
    private String operator;
    /** 备注。 */
    private String remark;
    /** 创建时间。 */
    private Date createTime;
}
