package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;

import lombok.Data;

/** 业务完成进度统计。 */
@Data
public class BusinessProgressVO {
    /** 审核通过的订单总数。 */
    private long totalApproved;
    /** 已标记完成的订单数。 */
    private long completed;
    /** 未完成订单数。 */
    private long uncompleted;
    /** 完成率（百分比，保留一位小数）。 */
    private BigDecimal completionRate;
}
