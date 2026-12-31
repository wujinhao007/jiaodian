package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

/** 救助金发放记录列表条目，含农户姓名与电话。 */
@Data
public class ReliefFundVO {
    /** 记录主键。 */
    private Long id;
    /** 农户主键。 */
    private Long userId;
    /** 农户姓名。 */
    private String farmerName;
    /** 农户电话。 */
    private String farmerPhone;
    /** 发放金额。 */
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
}
