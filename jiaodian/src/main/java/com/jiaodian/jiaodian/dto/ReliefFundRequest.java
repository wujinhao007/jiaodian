package com.jiaodian.jiaodian.dto;

import java.math.BigDecimal;
import java.util.Date;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 新增救助金发放记录的请求体。 */
@Data
public class ReliefFundRequest {
    /** 关联农户主键。 */
    @NotNull(message = "请选择发放农户")
    private Long userId;

    /** 发放金额，元。 */
    @NotNull(message = "发放金额不能为空")
    @DecimalMin(value = "0.01", message = "发放金额必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "发放金额最多保留两位小数")
    private BigDecimal amount;

    /** 发放时间。 */
    @NotNull(message = "发放时间不能为空")
    private Date grantTime;

    /** 发放原因。 */
    @Size(max = 128, message = "发放原因不能超过 128 个字符")
    private String reason;

    /** 经办人。 */
    @Size(max = 32, message = "经办人不能超过 32 个字符")
    private String operator;

    /** 备注。 */
    @Size(max = 255, message = "备注不能超过 255 个字符")
    private String remark;
}
