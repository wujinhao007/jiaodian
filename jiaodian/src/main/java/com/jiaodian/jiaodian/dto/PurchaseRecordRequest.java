package com.jiaodian.jiaodian.dto;

import java.math.BigDecimal;
import java.util.Date;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 新增收购收入记录的请求体；由 POST /ledger/incomes 反序列化。 */
@Data
public class PurchaseRecordRequest {
    /** 农作物名称。 */
    @NotBlank(message = "农作物名称不能为空")
    @Size(max = 50, message = "农作物名称不能超过 50 个字符")
    private String cropName;

    /** 收购数量。 */
    @NotNull(message = "收购数量不能为空")
    @DecimalMin(value = "0.01", message = "收购数量必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "收购数量最多保留两位小数")
    private BigDecimal quantity;

    /** 计量单位，留空时按千克保存。 */
    @Size(max = 10, message = "计量单位不能超过 10 个字符")
    private String unit;

    /** 收购所得金额。 */
    @NotNull(message = "收购金额不能为空")
    @DecimalMin(value = "0.01", message = "收购金额必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "收购金额最多保留两位小数")
    private BigDecimal amount;

    /** 收购时间。 */
    @NotNull(message = "收购时间不能为空")
    private Date purchaseTime;

    /** 备注。 */
    @Size(max = 255, message = "备注不能超过 255 个字符")
    private String remark;
}
