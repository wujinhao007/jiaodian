package com.jiaodian.jiaodian.dto;

import java.util.Date;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/** 管理员为指定农户代下农具租借的请求 DTO。 */
@Data
public class AdminRentalRequest {
    /** 代下单的农户用户 ID。 */
    @NotNull(message = "请选择农户")
    private Long farmerId;
    /** 要租借的农具主键。 */
    @NotNull(message = "农具 ID 不能为空")
    private Long toolId;
    /** 租借数量。 */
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
