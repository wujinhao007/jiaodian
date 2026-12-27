package com.jiaodian.jiaodian.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/** 映射 produce_varieties 表中的农产品品种明细。 */
@Data
@TableName("produce_varieties")
public class ProduceVariety {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long categoryId;
    private String name;
    private String image;
    private String description;
}
