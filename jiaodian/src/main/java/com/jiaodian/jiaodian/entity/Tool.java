package com.jiaodian.jiaodian.entity;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/** 映射 tools 表中的农具目录、单价和库存。 */
@Data
@TableName("tools")
public class Tool {
    /** 数据库自增主键。 */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 农具名称。 */
    private String name;
    /** 农具图片地址。 */
    private String image;
    /** 计量单位。 */
    private String unit;
    /** 单价，使用十进制定点数表示金额。 */
    private BigDecimal price;
    /** 农具说明。 */
    private String description;
    /** 可租借库存。 */
    private Integer stock;
    /** 库存预警阈值，库存低于该值时进入预警列表。 */
    private Integer stockWarning;
}
