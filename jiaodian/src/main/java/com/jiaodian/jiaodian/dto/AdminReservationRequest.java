package com.jiaodian.jiaodian.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/** 管理员为指定农户代下农资预定的请求 DTO。 */
@Data
public class AdminReservationRequest {
    /** 代下单的农户用户 ID。 */
    @NotNull(message = "请选择农户")
    private Long farmerId;
    /** 要预定的农资主键。 */
    @NotNull(message = "农资 ID 不能为空")
    private Long productId;
    /** 预定数量。 */
    @NotNull(message = "预定数量不能为空")
    @Positive(message = "预定数量必须大于 0")
    private Integer quantity;
}
