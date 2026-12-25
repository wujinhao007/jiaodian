package com.jiaodian.jiaodian.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * 创建农资预定的请求 DTO，由 POST /reservations 的 JSON 请求体提供。
 */
@Data
public class ReservationRequest {
    /** 要预定的农资主键。 */
    @NotNull(message = "农资 ID 不能为空")
    private Long productId;
    /** 申请预定数量。 */
    @NotNull(message = "预定数量不能为空")
    @Positive(message = "预定数量必须大于 0")
    private Integer quantity;
}
