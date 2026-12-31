package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

/** 农户收支明细中的单条业务记录，覆盖收购、预定、租借与救助金。 */
@Data
public class ProfitItemVO {
    /** 记录主键。 */
    private Long id;
    /** 业务名称，如品种名称、农资名称、农具名称或“救助金发放”。 */
    private String itemName;
    /** 数量；救助金没有数量。 */
    private BigDecimal quantity;
    /** 计量单位。 */
    private String unit;
    /** 金额。 */
    private BigDecimal amount;
    /** 业务发生时间。 */
    private Date time;
    /** 补充说明，如租期或备注。 */
    private String note;
}
