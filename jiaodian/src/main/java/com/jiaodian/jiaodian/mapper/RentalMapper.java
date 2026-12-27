package com.jiaodian.jiaodian.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.Rental;
import com.jiaodian.jiaodian.vo.RentalVO;

/**
 * rentals 表的数据访问接口；查询条件和基础 CRUD 由 MyBatis-Plus 提供。
 */
@Mapper
public interface RentalMapper extends BaseMapper<Rental> {
    @Select("SELECT r.id AS id, COALESCE(u.name, '未知') AS userName, "
            + "COALESCE(t.name, '未知') AS toolName, r.quantity AS quantity, "
            + "r.start_time AS startTime, r.end_time AS endTime, "
            + "r.create_time AS createTime, r.status AS status, "
            + "r.review_comment AS reviewComment, r.review_time AS reviewTime "
            + "FROM rentals r LEFT JOIN users u ON u.id = r.user_id "
            + "LEFT JOIN tools t ON t.id = r.tool_id "
            + "WHERE r.status = 'PENDING'")
    List<RentalVO> selectPendingWithNames();

    @Select("SELECT r.id AS id, r.tool_id AS toolId, COALESCE(t.name, '未知') AS toolName, "
            + "t.image AS image, r.quantity AS quantity, "
            + "r.start_time AS startTime, r.end_time AS endTime, "
            + "r.create_time AS createTime, r.status AS status, "
            + "r.review_comment AS reviewComment, r.review_time AS reviewTime "
            + "FROM rentals r LEFT JOIN tools t ON t.id = r.tool_id "
            + "WHERE r.user_id = #{userId}")
    List<RentalVO> selectMineWithToolName(@Param("userId") Long userId);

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

    @Update("UPDATE rentals SET completed = #{completed} WHERE id = #{id}")
    int updateCompletion(@Param("id") Long id, @Param("completed") boolean completed);
}
