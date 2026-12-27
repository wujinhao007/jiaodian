package com.jiaodian.jiaodian.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.jiaodian.jiaodian.vo.FarmerTransactionVO;

/** 管理员农户及已审核业务汇总查询。 */
@Mapper
public interface AdminManagementMapper {
    String RESERVATION_ROWS = "SELECT r.id AS id, '农资购买' AS recordType, "
            + "u.id AS farmerId, u.name AS farmerName, u.phone AS farmerPhone, "
            + "u.address AS farmerAddress, p.name AS itemName, p.unit AS unit, "
            + "r.quantity AS quantity, r.status AS status, r.create_time AS applicationTime, "
            + "r.review_time AS reviewTime, COALESCE(r.review_time, r.create_time) AS transactionTime, "
            + "r.review_comment AS reviewComment, r.completed AS completed, "
            + "CAST(NULL AS DATETIME) AS startTime, "
            + "CAST(NULL AS DATETIME) AS endTime "
            + "FROM reservations r JOIN users u ON u.id = r.user_id "
            + "JOIN products p ON p.id = r.product_id ";

    String RENTAL_ROWS = "SELECT r.id AS id, '农具租借' AS recordType, "
            + "u.id AS farmerId, u.name AS farmerName, u.phone AS farmerPhone, "
            + "u.address AS farmerAddress, t.name AS itemName, t.unit AS unit, "
            + "r.quantity AS quantity, r.status AS status, r.create_time AS applicationTime, "
            + "r.review_time AS reviewTime, COALESCE(r.review_time, r.create_time) AS transactionTime, "
            + "r.review_comment AS reviewComment, r.completed AS completed, "
            + "r.start_time AS startTime, r.end_time AS endTime "
            + "FROM rentals r JOIN users u ON u.id = r.user_id "
            + "JOIN tools t ON t.id = r.tool_id ";

    @Select(RESERVATION_ROWS
            + "WHERE r.status IN ('APPROVED', 'REJECTED') "
            + "UNION ALL "
            + RENTAL_ROWS
            + "WHERE r.status IN ('APPROVED', 'REJECTED') "
            + "ORDER BY transactionTime DESC, id DESC")
    List<FarmerTransactionVO> selectCompletedTransactions();

    @Select(RESERVATION_ROWS
            + "WHERE u.id = #{farmerId} "
            + "UNION ALL "
            + RENTAL_ROWS
            + "WHERE u.id = #{farmerId} "
            + "ORDER BY transactionTime DESC, id DESC")
    List<FarmerTransactionVO> selectTransactionsByFarmer(
            @Param("farmerId") Long farmerId);
}
