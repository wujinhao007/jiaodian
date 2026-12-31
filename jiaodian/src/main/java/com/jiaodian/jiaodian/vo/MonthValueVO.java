package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;

import lombok.Data;

/** 月度汇总中间结果，仅在 Service 组装趋势数据时使用。 */
@Data
public class MonthValueVO {
    /** 月份，1-12。 */
    private Integer month;
    /** 当月金额或笔数。 */
    private BigDecimal value;
}
