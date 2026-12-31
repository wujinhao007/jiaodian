package com.jiaodian.jiaodian.vo;

import lombok.Data;

/** 库存预警项，aggregate 自 products 与 tools 两张表。 */
@Data
public class StockWarningVO {
    /** 商品类型：product 农资，tool 农具。 */
    private String itemType;
    /** 商品或农具主键。 */
    private Long itemId;
    /** 名称。 */
    private String name;
    /** 计量单位。 */
    private String unit;
    /** 当前库存。 */
    private Integer stock;
    /** 预警阈值。 */
    private Integer threshold;
    /** 缺口数量 = 阈值 - 当前库存。 */
    private Integer gap;
}
