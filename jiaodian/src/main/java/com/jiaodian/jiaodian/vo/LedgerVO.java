package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

/** 记账本接口的返回结构：账单明细与收入、支出合计。 */
@Data
public class LedgerVO {
    /** 总收入（收购收入合计）。 */
    private BigDecimal totalIncome;
    /** 总支出（审核通过的农资预定与农具租借合计）。 */
    private BigDecimal totalExpense;
    /** 按时间倒序排列的账单明细。 */
    private List<LedgerEntryVO> entries;
}
