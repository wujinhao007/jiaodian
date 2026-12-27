package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;
import java.util.Date;

import lombok.Data;

/**
 * 记账本中的一条账单：农资预定、农具租借或收购收入。
 */
@Data
public class LedgerEntryVO {
    /** 前端列表使用的唯一键，格式为“来源-主键”，例如 reservation-12。 */
    private String entryKey;
    /** 账单来源：RESERVATION、RENTAL 或 PURCHASE。 */
    private String source;
    /** 农资名称、农具名称或收购品种。 */
    private String title;
    /** 数量。 */
    private BigDecimal quantity;
    /** 计量单位。 */
    private String unit;
    /** 金额（元）。 */
    private BigDecimal amount;
    /** 支出单的审核状态；收购收入为空。 */
    private String status;
    /** 账单时间：支出为下单时间，收入为收购时间。 */
    private Date time;
    /** 补充说明，例如租期或收入备注。 */
    private String note;
}
