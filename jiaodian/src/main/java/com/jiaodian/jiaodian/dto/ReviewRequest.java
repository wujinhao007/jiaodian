package com.jiaodian.jiaodian.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 预定和租借审核共用的请求 DTO；status 由审核接口请求体提供。
 */
@Data
public class ReviewRequest {
    /** 审核结果，只允许 APPROVED 或 REJECTED。 */
    @NotBlank(message = "审核状态不能为空")
    @Pattern(regexp = "APPROVED|REJECTED", message = "审核状态必须是通过或拒绝")
    private String status;

    @Size(max = 500, message = "审核意见不能超过 500 个字符")
    private String comment;
}
