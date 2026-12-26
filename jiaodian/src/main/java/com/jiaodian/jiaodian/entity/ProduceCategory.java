package com.jiaodian.jiaodian.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/** 映射 produce_categories 表中的产品中心品类。 */
@Data
@TableName("produce_categories")
public class ProduceCategory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String slug;
    private String name;
    private String image;
    private String description;
}
