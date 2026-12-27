package com.jiaodian.jiaodian.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 映射 memos 表，保存用户的备忘事项。 */
@Data
@TableName("memos")
public class Memo {
    /** 数据库自增主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 备忘所属用户主键，对应 user_id。 */
    private Long userId;
    /** 备忘内容。 */
    private String content;
    /** 创建时间。 */
    private Date createTime;
    /** 最近一次修改时间。 */
    private Date updateTime;
}
