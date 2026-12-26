package com.jiaodian.jiaodian.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员创建或更新农具时使用的输入 DTO。
 */
@Data
public class ToolRequest {
    /** 农具名称。 */
    @NotBlank(message = "农具名称不能为空")
    @Size(max = 50, message = "农具名称不能超过 50 个字符")
    private String name;
    /** 计量单位。 */
    @NotBlank(message = "计量单位不能为空")
    @Size(max = 10, message = "计量单位不能超过 10 个字符")
    private String unit;
    /** 单价，使用十进制定点数避免浮点金额误差。 */
    @NotNull(message = "租金不能为空")
    @DecimalMin(value = "0.00", message = "租金不能小于 0")
    @Digits(integer = 8, fraction = 2, message = "租金最多支持 8 位整数和 2 位小数")
    private BigDecimal price;
    /** 可供预定的剩余数量。 */
    @NotNull(message = "农具库存不能为空")
    @PositiveOrZero(message = "农具库存不能小于 0")
    private Integer stock;
    /** 农具说明。 */
    @Size(max = 2000, message = "农具说明不能超过 2000 个字符")
    private String description;
    /** 农具图片地址。 */
    @Size(max = 255, message = "图片地址不能超过 255 个字符")
    private String image;
}
