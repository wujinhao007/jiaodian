package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;
import java.util.List;

import com.jiaodian.jiaodian.entity.User;

import lombok.Data;

/** 单农户收支全明细。 */
@Data
public class ProfitDetailVO {
    /** 农户基本信息。 */
    private User farmer;
    /** 农产品收购收入。 */
    private BigDecimal purchaseIncome;
    /** 农资预定支出。 */
    private BigDecimal reservationExpense;
    /** 农具租借支出。 */
    private BigDecimal rentalExpense;
    /** 救助金收入，不计入净收益。 */
    private BigDecimal reliefAmount;
    /** 净收益。 */
    private BigDecimal netProfit;
    /** 交易总笔数。 */
    private long transactionCount;
    /** 收购明细。 */
    private List<ProfitItemVO> purchases;
    /** 农资预定明细。 */
    private List<ProfitItemVO> reservations;
    /** 农具租借明细。 */
    private List<ProfitItemVO> rentals;
    /** 救助金发放明细。 */
    private List<ProfitItemVO> reliefs;
}
