package com.jiaodian.jiaodian.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 精美图集照片的新增和编辑请求。 */
@Data
public class GalleryPhotoRequest {
    @NotBlank(message = "图片标题不能为空")
    @Size(max = 100, message = "图片标题不能超过 100 个字符")
    private String title;

    @NotBlank(message = "请添加图片")
    @Size(max = 255, message = "图片地址不能超过 255 个字符")
    @Pattern(regexp = "^(https?://\\S+|/(?!/)\\S*)$", message = "图片地址无效")
    private String image;

    @Size(max = 500, message = "图片说明不能超过 500 个字符")
    private String description;

    @Size(max = 255, message = "视频地址不能超过 255 个字符")
    private String video;
}
