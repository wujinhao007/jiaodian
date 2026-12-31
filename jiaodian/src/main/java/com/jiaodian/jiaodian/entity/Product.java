package com.jiaodian.jiaodian.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 映射 products 表的农资目录及库存记录。 */
@Data
@TableName("products")
public class Product {
    /** 数据库自增主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 农资名称。 */
    private String name;
    /** 农资分类。 */
    private String category;
    /** 农资图片地址。 */
    private String image;
    /** 计量单位。 */
    private String unit;
    /** 单价，使用十进制定点数保存金额。 */
    private BigDecimal price;
    /** 可预定库存。 */
    private Integer stock;
    /** 库存预警阈值，库存低于该值时进入预警列表。 */
    private Integer stockWarning;
    /** 农资说明。 */
    private String description;
}
