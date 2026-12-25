package com.jiaodian.jiaodian.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.Rental;

import java.util.Date;

/**
 * rentals 表的数据访问接口；查询条件和基础 CRUD 由 MyBatis-Plus 提供。
 */
@Mapper
public interface RentalMapper extends BaseMapper<Rental> {
    @Select("SELECT COALESCE(SUM(quantity), 0) FROM rentals "
            + "WHERE tool_id = #{toolId} AND status IN ('PENDING', 'APPROVED') "
            + "AND start_time < #{endTime} AND end_time > #{startTime}")
    Long sumReservedQuantity(
            @Param("toolId") Long toolId,
            @Param("startTime") Date startTime,
            @Param("endTime") Date endTime);

    @Update("UPDATE rentals SET status = #{status}, reviewer_id = #{reviewerId}, "
            + "review_comment = #{comment}, review_time = #{reviewTime} "
            + "WHERE id = #{id} AND status = 'PENDING'")
    int updatePendingStatus(
            @Param("id") Long id,
            @Param("status") String status,
            @Param("reviewerId") Long reviewerId,
            @Param("comment") String comment,
            @Param("reviewTime") Date reviewTime);
}
