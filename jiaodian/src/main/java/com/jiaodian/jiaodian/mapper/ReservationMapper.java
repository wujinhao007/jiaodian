package com.jiaodian.jiaodian.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.Reservation;
import com.jiaodian.jiaodian.vo.ReservationVO;

/**
 * reservations 表的数据访问接口；继承 MyBatis-Plus 的通用 CRUD 方法。
 */
@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {
    @Select("SELECT r.id AS id, COALESCE(u.name, '未知') AS userName, "
            + "COALESCE(p.name, '未知') AS productName, r.quantity AS quantity, "
            + "r.status AS status, r.create_time AS createTime, "
            + "r.review_comment AS reviewComment, r.review_time AS reviewTime "
            + "FROM reservations r LEFT JOIN users u ON u.id = r.user_id "
            + "LEFT JOIN products p ON p.id = r.product_id "
            + "WHERE r.status = 'PENDING'")
    List<ReservationVO> selectPendingWithNames();

    @Select("SELECT r.id AS id, r.product_id AS productId, COALESCE(p.name, '未知') AS productName, "
            + "p.image AS image, r.quantity AS quantity, r.status AS status, r.create_time AS createTime, "
            + "r.review_comment AS reviewComment, r.review_time AS reviewTime "
            + "FROM reservations r LEFT JOIN products p ON p.id = r.product_id "
            + "WHERE r.user_id = #{userId}")
    List<ReservationVO> selectMineWithProductName(@Param("userId") Long userId);

    @Update("UPDATE reservations SET status = #{status}, reviewer_id = #{reviewerId}, "
            + "review_comment = #{comment}, review_time = #{reviewTime} "
            + "WHERE id = #{id} AND status = 'PENDING'")
    int updatePendingStatus(
            @Param("id") Long id,
            @Param("status") String status,
            @Param("reviewerId") Long reviewerId,
            @Param("comment") String comment,
            @Param("reviewTime") Date reviewTime);

    @Update("UPDATE reservations SET completed = #{completed} WHERE id = #{id}")
    int updateCompletion(@Param("id") Long id, @Param("completed") boolean completed);
}
