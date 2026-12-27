package com.jiaodian.jiaodian.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.jiaodian.jiaodian.vo.LedgerEntryVO;

/**
 * 记账本的组合查询：把预定、租借支出和收购收入统一转换成账单明细。
 */
@Mapper
public interface LedgerMapper {
    @Select("SELECT CONCAT('reservation-', r.id) AS entryKey, 'RESERVATION' AS source, "
            + "COALESCE(p.name, '农资') AS title, r.quantity AS quantity, "
            + "COALESCE(p.unit, '份') AS unit, "
            + "COALESCE(NULLIF(r.unit_price, 0), p.price, 0) * r.quantity AS amount, "
            + "r.status AS status, r.create_time AS time, NULL AS note "
            + "FROM reservations r LEFT JOIN products p ON p.id = r.product_id "
            + "WHERE r.user_id = #{userId}")
    List<LedgerEntryVO> selectReservationExpenses(@Param("userId") Long userId);

    @Select("SELECT CONCAT('rental-', r.id) AS entryKey, 'RENTAL' AS source, "
            + "COALESCE(t.name, '农具') AS title, r.quantity AS quantity, "
            + "COALESCE(t.unit, '份') AS unit, "
            + "COALESCE(NULLIF(r.unit_price, 0), t.price, 0) * r.quantity AS amount, "
            + "r.status AS status, r.create_time AS time, "
            + "CONCAT('租期 ', DATE_FORMAT(r.start_time, '%Y-%m-%d'), ' 至 ', "
            + "DATE_FORMAT(r.end_time, '%Y-%m-%d')) AS note "
            + "FROM rentals r LEFT JOIN tools t ON t.id = r.tool_id "
            + "WHERE r.user_id = #{userId}")
    List<LedgerEntryVO> selectRentalExpenses(@Param("userId") Long userId);

    @Select("SELECT CONCAT('purchase-', id) AS entryKey, 'PURCHASE' AS source, "
            + "crop_name AS title, quantity AS quantity, unit AS unit, amount AS amount, "
            + "NULL AS status, purchase_time AS time, remark AS note "
            + "FROM purchase_records WHERE user_id = #{userId}")
    List<LedgerEntryVO> selectPurchaseIncomes(@Param("userId") Long userId);
}
