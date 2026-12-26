package com.jiaodian.jiaodian.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 产品中心品类的新增和编辑请求。 */
@Data
public class ProduceCategoryRequest {
    @NotBlank(message = "页面标识不能为空")
    @Size(max = 60, message = "页面标识不能超过 60 个字符")
    @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*", message = "页面标识仅支持小写字母、数字和连字符")
    private String slug;

    @NotBlank(message = "产品名称不能为空")
    @Size(max = 50, message = "产品名称不能超过 50 个字符")
    private String name;

    @Size(max = 255, message = "图片地址不能超过 255 个字符")
    @Pattern(regexp = "^(https?://\\S+|/(?!/)\\S*)$", message = "图片地址无效")
    private String image;

    @Size(max = 2000, message = "产品介绍不能超过 2000 个字符")
    private String description;
}
