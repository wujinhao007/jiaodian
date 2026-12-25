package com.jiaodian.jiaodian.dto;

import lombok.Data;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

/** 当前用户更新个人资料时使用的输入 DTO。 */
@Data
public class ProfileRequest {
    @Size(max = 50, message = "姓名不能超过 50 个字符")
    private String name;
    @Pattern(regexp = "^$|^[+0-9()\\-\\s]{7,20}$", message = "联系电话格式不正确")
    private String phone;
    @Size(max = 255, message = "地址不能超过 255 个字符")
    private String address;
}
