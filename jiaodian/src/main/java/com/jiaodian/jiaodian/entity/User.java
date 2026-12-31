package com.jiaodian.jiaodian.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/** 映射 users 表的用户资料及登录信息。 */
@Data
@TableName("users")
public class User {
    /** 数据库自增主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 登录用户名。 */
    private String username;

    /** 密码哈希；仅允许反序列化输入，序列化响应时不输出。 */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    /** 用户角色，例如 ADMIN 或 FARMER。 */
    private String role;
    /** 用户显示姓名。 */
    private String name;
    /** 联系电话。 */
    private String phone;
    /** 联系地址。 */
    private String address;
    /** 所属负责人或组长信息。 */
    private String leader;
    /** 注册时间；早期账号可能为空。 */
    private Date createTime;
}