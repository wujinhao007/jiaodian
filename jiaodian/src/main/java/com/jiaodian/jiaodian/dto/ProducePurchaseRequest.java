package com.jiaodian.jiaodian.dto;

import java.math.BigDecimal;
import java.util.Date;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 新增或编辑农产品收购记录的请求体；总金额由重量乘以单价自动计算。 */
@Data
public class ProducePurchaseRequest {
    /** 关联农户主键。 */
    @NotNull(message = "请选择收购农户")
    private Long userId;

    /** 农产品品种名称。 */
    @NotBlank(message = "品种名称不能为空")
    @Size(max = 64, message = "品种名称不能超过 64 个字符")
    private String varietyName;

    /** 收购重量，单位公斤。 */
    @NotNull(message = "收购重量不能为空")
    @DecimalMin(value = "0.01", message = "收购重量必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "收购重量最多保留两位小数")
    private BigDecimal weight;

    /** 收购单价，元/公斤。 */
    @NotNull(message = "收购单价不能为空")
    @DecimalMin(value = "0.01", message = "收购单价必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "收购单价最多保留两位小数")
    private BigDecimal unitPrice;

    /** 收购发生时间。 */
    @NotNull(message = "收购时间不能为空")
    private Date purchaseTime;

    /** 经办人。 */
    @Size(max = 32, message = "经办人不能超过 32 个字符")
    private String operator;

    /** 备注。 */
    @Size(max = 255, message = "备注不能超过 255 个字符")
    private String remark;
}
