package com.jiaodian.jiaodian.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.Reservation;

/**
 * reservations 表的数据访问接口；继承 MyBatis-Plus 的通用 CRUD 方法。
 */
@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {
    @Update("UPDATE reservations SET status = #{status}, reviewer_id = #{reviewerId}, "
            + "review_comment = #{comment}, review_time = #{reviewTime} "
            + "WHERE id = #{id} AND status = 'PENDING'")
    int updatePendingStatus(
            @Param("id") Long id,
            @Param("status") String status,
            @Param("reviewerId") Long reviewerId,
            @Param("comment") String comment,
            @Param("reviewTime") java.util.Date reviewTime);
}
