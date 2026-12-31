package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;

import lombok.Data;

/** 合作社全局营收概览。 */
@Data
public class RevenueOverviewVO {
    /** 农资销售收入。 */
    private BigDecimal productIncome;
    /** 农具租借收入。 */
    private BigDecimal toolIncome;
    /** 总收入。 */
    private BigDecimal totalIncome;
    /** 农产品收购支出。 */
    private BigDecimal purchaseExpense;
    /** 救助金支出。 */
    private BigDecimal reliefExpense;
    /** 总支出。 */
    private BigDecimal totalExpense;
    /** 净利润。 */
    private BigDecimal netProfit;
    /** 交易总笔数。 */
    private long transactionCount;
    /** 活跃农户数。 */
    private long activeFarmers;
}
