package com.jiaodian.jiaodian.vo;

import java.math.BigDecimal;

import lombok.Data;

/** 农户收支与净收益排行条目。 */
@Data
public class FarmerProfitVO {
    /** 农户主键。 */
    private Long farmerId;
    /** 农户姓名，未填写时回退为账号。 */
    private String farmerName;
    /** 联系电话。 */
    private String phone;
    /** 农产品收购收入。 */
    private BigDecimal purchaseIncome;
    /** 审核通过的农资预定支出。 */
    private BigDecimal reservationExpense;
    /** 审核通过的农具租借支出。 */
    private BigDecimal rentalExpense;
    /** 净收益 = 收购收入 - 农资支出 - 租借支出。 */
    private BigDecimal netProfit;
    /** 交易总笔数。 */
    private long transactionCount;
}
