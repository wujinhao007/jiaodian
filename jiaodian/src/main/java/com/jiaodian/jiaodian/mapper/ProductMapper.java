package com.jiaodian.jiaodian.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.Product;

/**
 * products 表的数据访问接口；继承通用主键查询、插入、更新和删除操作。
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    @Update("UPDATE products SET stock = stock - #{quantity} "
            + "WHERE id = #{productId} AND stock >= #{quantity}")
    int reserveStock(@Param("productId") Long productId, @Param("quantity") int quantity);

    @Update("UPDATE products SET stock = stock + #{quantity} WHERE id = #{productId}")
    int restoreStock(@Param("productId") Long productId, @Param("quantity") int quantity);
}
