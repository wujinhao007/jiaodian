package com.jiaodian.jiaodian.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.Product;

import java.math.BigDecimal;

/**
 * products 表的数据访问接口；继承通用主键查询、插入、更新和删除操作。
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    @Update("UPDATE products SET name = #{name}, category = #{category}, "
            + "unit = #{unit}, price = #{price}, description = #{description}, image = #{image} "
            + "WHERE id = #{id}")
    int updateDetails(
            @Param("id") Long id,
            @Param("name") String name,
            @Param("category") String category,
            @Param("unit") String unit,
            @Param("price") BigDecimal price,
            @Param("description") String description,
            @Param("image") String image);

    @Update("UPDATE products SET stock = stock - #{quantity} "
            + "WHERE id = #{productId} AND stock >= #{quantity}")
    int reserveStock(@Param("productId") Long productId, @Param("quantity") int quantity);

    @Update("UPDATE products SET stock = stock + #{quantity} WHERE id = #{productId}")
    int restoreStock(@Param("productId") Long productId, @Param("quantity") int quantity);
}
