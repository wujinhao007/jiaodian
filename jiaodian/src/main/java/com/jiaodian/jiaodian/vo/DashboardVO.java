package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;

import lombok.Data;

/** 管理员首页数据概览。 */
@Data
public class DashboardVO {
    /** 全部农户数。 */
    private long totalFarmers;
    /** 统计周期内新增农户数。 */
    private long newFarmers;
    /** 待审核农资预定数。 */
    private long pendingReservations;
    /** 待审核农具租借数。 */
    private long pendingRentals;
    /** 库存预警项总数（农资 + 农具）。 */
    private long stockWarningCount;
    /** 统计周期内农资预定总单量。 */
    private long reservationCount;
    /** 统计周期内农具租借总单量。 */
    private long rentalCount;
    /** 统计周期内审核通过率（百分比，保留一位小数）。 */
    private BigDecimal approvalRate;
    /** 统计周期内合作社总收入。 */
    private BigDecimal totalIncome;
    /** 统计周期内合作社总支出。 */
    private BigDecimal totalExpense;
    /** 统计周期内合作社净利润。 */
    private BigDecimal netProfit;
}
