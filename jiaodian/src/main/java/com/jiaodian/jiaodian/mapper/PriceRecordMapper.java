package com.jiaodian.jiaodian.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** price_records 表的轻量查询接口；当前用于保护已有价格历史记录。 */
@Mapper
public interface PriceRecordMapper {
    @Select("SELECT COUNT(*) FROM price_records WHERE product_id = #{productId}")
    Long countByProductId(@Param("productId") Long productId);
}
