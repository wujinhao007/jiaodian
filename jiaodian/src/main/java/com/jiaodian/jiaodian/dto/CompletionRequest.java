package com.jiaodian.jiaodian.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 管理员标记农资预定或农具租借是否已完成的请求 DTO。 */
@Data
public class CompletionRequest {
    /** 是否标记为已完成。 */
    @NotNull(message = "完成状态不能为空")
    private Boolean completed;
}
