package com.jiaodian.jiaodian.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 发布通知 API 的输入 DTO；仅承载客户端可提交的通知字段，不包含数据库主键和创建时间。
 */
@Data
public class NotificationRequest {
    /** 通知标题。 */
    @NotBlank(message = "通知标题不能为空")
    private String title;
    /** 通知正文。 */
    @NotBlank(message = "通知内容不能为空")
    private String content;
    /** 新闻分类，仅允许合作社通知或行业新闻。 */
    @NotBlank(message = "请选择新闻分类")
    @Pattern(regexp = "COMPANY|INDUSTRY", message = "新闻分类无效")
    private String category;
    /** 可选的相关页面或外部资源链接。 */
    private String link;
}
