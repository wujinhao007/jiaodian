package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;

import lombok.Data;

/** 农资销量与销售额排行条目。 */
@Data
public class ProductRankVO {
    /** 排名，从 1 开始。 */
    private int rank;
    /** 农资主键。 */
    private Long productId;
    /** 农资名称。 */
    private String name;
    /** 计量单位。 */
    private String unit;
    /** 累计销量。 */
    private BigDecimal quantity;
    /** 累计销售额。 */
    private BigDecimal amount;
}
