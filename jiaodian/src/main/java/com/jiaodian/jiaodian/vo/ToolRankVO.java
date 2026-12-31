package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;

import lombok.Data;

/** 农具租借利用率排行条目。 */
@Data
public class ToolRankVO {
    /** 排名，从 1 开始。 */
    private int rank;
    /** 农具主键。 */
    private Long toolId;
    /** 农具名称。 */
    private String name;
    /** 计量单位。 */
    private String unit;
    /** 累计租借次数（单量）。 */
    private BigDecimal rentCount;
    /** 累计租借天数。 */
    private BigDecimal rentDays;
}
