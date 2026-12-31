package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;

import lombok.Data;

/** 品类占比分布条目，供饼图使用。 */
@Data
public class CategoryDistributionVO {
    /** 分类名称。 */
    private String name;
    /** 金额。 */
    private BigDecimal amount;
    /** 占比（百分比，保留一位小数）。 */
    private BigDecimal ratio;
}
