package com.jiaodian.jiaodian.dto;

import java.util.Date;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * 创建租借单的请求 DTO，由 POST /rentals 的 JSON 请求体反序列化得到。
 */
@Data
public class RentalRequest {
    /** 要租借的农具主键。 */
    @NotNull(message = "农具 ID 不能为空")
    private Long toolId;
    /** 申请租借数量。 */
    @NotNull(message = "租借数量不能为空")
    @Positive(message = "租借数量必须大于 0")
    private Integer quantity;
    /** 租借开始时间。 */
    @NotNull(message = "租借开始时间不能为空")
    private Date startTime;
    /** 计划归还时间。 */
    @NotNull(message = "归还时间不能为空")
    private Date endTime;
}
