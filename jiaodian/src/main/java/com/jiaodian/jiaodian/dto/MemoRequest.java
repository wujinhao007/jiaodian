package com.jiaodian.jiaodian.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 新增或编辑备忘事项的请求体。 */
@Data
public class MemoRequest {
    /** 备忘内容。 */
    @NotBlank(message = "备忘内容不能为空")
    @Size(max = 1000, message = "备忘内容不能超过 1000 个字符")
    private String content;
}
