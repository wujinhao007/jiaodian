package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;

import lombok.Data;

/** 审核效率统计，时长单位为小时。 */
@Data
public class ReviewEfficiencyVO {
    /** 已审核订单的平均审核时长（小时）。 */
    private BigDecimal avgReviewHours;
    /** 待审核订单的平均等待时长（小时）。 */
    private BigDecimal avgPendingHours;
    /** 当前待审核农资预定数。 */
    private long pendingReservations;
    /** 当前待审核农具租借数。 */
    private long pendingRentals;
}
