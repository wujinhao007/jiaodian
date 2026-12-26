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
 * 管理员创建或更新农资时使用的输入 DTO。
 */
@Data
public class ProductRequest {
    /** 农资名称。 */
    @NotBlank(message = "农资名称不能为空")
    @Size(max = 50, message = "农资名称不能超过 50 个字符")
    private String name;
    /** 农资分类。 */
    @NotBlank(message = "农资分类不能为空")
    @Size(max = 10, message = "农资分类不能超过 10 个字符")
    private String category;
    /** 计量单位。 */
    @NotBlank(message = "计量单位不能为空")
    @Size(max = 10, message = "计量单位不能超过 10 个字符")
    private String unit;
    /** 单价，使用十进制定点数避免浮点金额误差。 */
    @NotNull(message = "农资价格不能为空")
    @DecimalMin(value = "0.00", message = "农资价格不能小于 0")
    @Digits(integer = 8, fraction = 2, message = "农资价格最多支持 8 位整数和 2 位小数")
    private BigDecimal price;
    /** 可供预定的库存数量。 */
    @NotNull(message = "农资库存不能为空")
    @PositiveOrZero(message = "农资库存不能小于 0")
    private Integer stock;
    /** 农资说明。 */
    @Size(max = 2000, message = "农资说明不能超过 2000 个字符")
    private String description;
    /** 农资图片地址。 */
    @Size(max = 255, message = "图片地址不能超过 255 个字符")
    private String image;
}
