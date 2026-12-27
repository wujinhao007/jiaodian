package com.jiaodian.jiaodian.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 农产品品种的新增和编辑请求。 */
@Data
public class ProduceVarietyRequest {
    @NotNull(message = "所属分类不能为空")
    private Long categoryId;

    @NotBlank(message = "品种名称不能为空")
    @Size(max = 50, message = "品种名称不能超过 50 个字符")
    private String name;

    @Size(max = 255, message = "图片地址不能超过 255 个字符")
    @Pattern(regexp = "^(https?://\\S+|/(?!/)\\S*)$", message = "图片地址无效")
    private String image;

    @Size(max = 1000, message = "品种介绍不能超过 1000 个字符")
    private String description;
}
