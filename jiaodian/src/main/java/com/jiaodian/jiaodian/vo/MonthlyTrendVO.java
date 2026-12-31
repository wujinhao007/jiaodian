package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;

import lombok.Data;

/** 月度趋势条目，供折线图使用。 */
@Data
public class MonthlyTrendVO {
    /** 月份，1-12。 */
    private int month;
    /** 当月订单量。 */
    private long orderCount;
    /** 当月收入。 */
    private BigDecimal income;
    /** 当月支出。 */
    private BigDecimal expense;
    /** 当月净利润。 */
    private BigDecimal profit;
}
