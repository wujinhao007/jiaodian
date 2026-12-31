package com.jiaodian.jiaodian.mapper;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.jiaodian.jiaodian.vo.FarmerProfitVO;
import com.jiaodian.jiaodian.vo.MonthValueVO;
import com.jiaodian.jiaodian.vo.ProductRankVO;
import com.jiaodian.jiaodian.vo.ProfitItemVO;
import com.jiaodian.jiaodian.vo.StockWarningVO;
import com.jiaodian.jiaodian.vo.ToolRankVO;

/**
 * 数据统计的聚合查询；所有金额与笔数均交给数据库一次性聚合，避免 N+1 查询。
 * 业务发生时间统一取 COALESCE(review_time, create_time)，即审核通过时间优先。
 */
@Mapper
public interface StatisticsMapper {
    /** 农资预定金额：优先使用下单时的单价快照，快照为空时回退商品现价。 */
    String RESERVATION_AMOUNT = "COALESCE(NULLIF(r.unit_price, 0), p.price, 0) * r.quantity";
    /** 农具租借金额：优先使用下单时的单价快照，快照为空时回退农具现价。 */
    String RENTAL_AMOUNT = "COALESCE(NULLIF(r.unit_price, 0), t.price, 0) * r.quantity";

    /** 农户收支排行的公共查询体。 */
    String FARMER_PROFIT_BASE = "SELECT u.id AS farmerId, "
            + "COALESCE(NULLIF(u.name, ''), u.username) AS farmerName, u.phone AS phone, "
            + "COALESCE(pu.income, 0) AS purchaseIncome, "
            + "COALESCE(re.expense, 0) AS reservationExpense, "
            + "COALESCE(ra.expense, 0) AS rentalExpense, "
            + "COALESCE(pu.income, 0) - COALESCE(re.expense, 0) - COALESCE(ra.expense, 0) AS netProfit, "
            + "COALESCE(pu.cnt, 0) + COALESCE(re.cnt, 0) + COALESCE(ra.cnt, 0) AS transactionCount "
            + "FROM users u "
            + "LEFT JOIN (SELECT user_id, SUM(total_amount) AS income, COUNT(*) AS cnt "
            + "FROM produce_purchase WHERE purchase_time BETWEEN #{start} AND #{end} "
            + "GROUP BY user_id) pu ON pu.user_id = u.id "
            + "LEFT JOIN (SELECT r.user_id, SUM(" + RESERVATION_AMOUNT + ") AS expense, COUNT(*) AS cnt "
            + "FROM reservations r JOIN products p ON p.id = r.product_id "
            + "WHERE r.status = 'APPROVED' AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end} "
            + "GROUP BY r.user_id) re ON re.user_id = u.id "
            + "LEFT JOIN (SELECT r.user_id, SUM(" + RENTAL_AMOUNT + ") AS expense, COUNT(*) AS cnt "
            + "FROM rentals r JOIN tools t ON t.id = r.tool_id "
            + "WHERE r.status = 'APPROVED' AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end} "
            + "GROUP BY r.user_id) ra ON ra.user_id = u.id "
            + "WHERE u.role = 'FARMER' ";

    /** 农资排行公共查询体。 */
    String PRODUCT_RANK_BASE = "SELECT p.id AS productId, p.name AS name, p.unit AS unit, "
            + "SUM(r.quantity) AS quantity, SUM(" + RESERVATION_AMOUNT + ") AS amount "
            + "FROM reservations r JOIN products p ON p.id = r.product_id "
            + "WHERE r.status = 'APPROVED' AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end} "
            + "GROUP BY p.id, p.name, p.unit ";

    @Select("SELECT COUNT(*) FROM users WHERE role = 'FARMER'")
    long countFarmers();

    @Select("SELECT COUNT(*) FROM users WHERE role = 'FARMER' "
            + "AND create_time BETWEEN #{start} AND #{end}")
    long countNewFarmers(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COUNT(*) FROM reservations WHERE status = 'PENDING'")
    long countPendingReservations();

    @Select("SELECT COUNT(*) FROM rentals WHERE status = 'PENDING'")
    long countPendingRentals();

    @Select("SELECT COUNT(*) FROM reservations WHERE create_time BETWEEN #{start} AND #{end}")
    long countReservations(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COUNT(*) FROM rentals WHERE create_time BETWEEN #{start} AND #{end}")
    long countRentals(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COUNT(*) FROM reservations WHERE status = #{status} "
            + "AND create_time BETWEEN #{start} AND #{end}")
    long countReservationsByStatus(@Param("status") String status,
            @Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COUNT(*) FROM rentals WHERE status = #{status} "
            + "AND create_time BETWEEN #{start} AND #{end}")
    long countRentalsByStatus(@Param("status") String status,
            @Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COUNT(*) FROM reservations r WHERE r.status = 'APPROVED' "
            + "AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end}")
    long countApprovedReservations(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COUNT(*) FROM reservations r WHERE r.status = 'APPROVED' AND r.completed = 1 "
            + "AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end}")
    long countCompletedReservations(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COUNT(*) FROM rentals r WHERE r.status = 'APPROVED' "
            + "AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end}")
    long countApprovedRentals(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COUNT(*) FROM rentals r WHERE r.status = 'APPROVED' AND r.completed = 1 "
            + "AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end}")
    long countCompletedRentals(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COALESCE(SUM(" + RESERVATION_AMOUNT + "), 0) "
            + "FROM reservations r JOIN products p ON p.id = r.product_id "
            + "WHERE r.status = 'APPROVED' AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end}")
    BigDecimal sumApprovedReservationAmount(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COALESCE(SUM(" + RENTAL_AMOUNT + "), 0) "
            + "FROM rentals r JOIN tools t ON t.id = r.tool_id "
            + "WHERE r.status = 'APPROVED' AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end}")
    BigDecimal sumApprovedRentalAmount(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM produce_purchase "
            + "WHERE purchase_time BETWEEN #{start} AND #{end}")
    BigDecimal sumPurchaseAmount(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COUNT(*) FROM produce_purchase WHERE purchase_time BETWEEN #{start} AND #{end}")
    long countPurchases(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COALESCE(SUM(amount), 0) FROM relief_fund "
            + "WHERE grant_time BETWEEN #{start} AND #{end}")
    BigDecimal sumReliefAmount(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT COUNT(*) FROM ("
            + "SELECT user_id FROM reservations WHERE status = 'APPROVED' "
            + "AND COALESCE(review_time, create_time) BETWEEN #{start} AND #{end} "
            + "UNION SELECT user_id FROM rentals WHERE status = 'APPROVED' "
            + "AND COALESCE(review_time, create_time) BETWEEN #{start} AND #{end} "
            + "UNION SELECT user_id FROM produce_purchase WHERE purchase_time BETWEEN #{start} AND #{end}"
            + ") t")
    long countActiveFarmers(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT 'product' AS itemType, id AS itemId, name AS name, unit AS unit, "
            + "stock AS stock, stock_warning AS threshold, (stock_warning - stock) AS gap "
            + "FROM products WHERE stock < stock_warning "
            + "UNION ALL "
            + "SELECT 'tool' AS itemType, id AS itemId, name AS name, unit AS unit, "
            + "stock AS stock, stock_warning AS threshold, (stock_warning - stock) AS gap "
            + "FROM tools WHERE stock < stock_warning "
            + "ORDER BY gap DESC, itemId ASC")
    List<StockWarningVO> selectStockWarnings();

    @Select("SELECT CAST(ROUND(AVG(t.minutes) / 60, 1) AS DECIMAL(10,1)) FROM ("
            + "SELECT TIMESTAMPDIFF(MINUTE, create_time, review_time) AS minutes FROM reservations "
            + "WHERE review_time IS NOT NULL AND COALESCE(review_time, create_time) BETWEEN #{start} AND #{end} "
            + "UNION ALL "
            + "SELECT TIMESTAMPDIFF(MINUTE, create_time, review_time) FROM rentals "
            + "WHERE review_time IS NOT NULL AND COALESCE(review_time, create_time) BETWEEN #{start} AND #{end}"
            + ") t")
    BigDecimal avgReviewHours(@Param("start") Date start, @Param("end") Date end);

    @Select("SELECT CAST(ROUND(AVG(t.minutes) / 60, 1) AS DECIMAL(10,1)) FROM ("
            + "SELECT TIMESTAMPDIFF(MINUTE, create_time, NOW()) AS minutes FROM reservations "
            + "WHERE status = 'PENDING' "
            + "UNION ALL "
            + "SELECT TIMESTAMPDIFF(MINUTE, create_time, NOW()) FROM rentals WHERE status = 'PENDING'"
            + ") t")
    BigDecimal avgPendingHours();

    @Select(PRODUCT_RANK_BASE + "ORDER BY amount DESC, quantity DESC, p.id ASC LIMIT #{limit}")
    List<ProductRankVO> selectProductRankByAmount(@Param("start") Date start,
            @Param("end") Date end, @Param("limit") int limit);

    @Select(PRODUCT_RANK_BASE + "ORDER BY quantity DESC, amount DESC, p.id ASC LIMIT #{limit}")
    List<ProductRankVO> selectProductRankByQuantity(@Param("start") Date start,
            @Param("end") Date end, @Param("limit") int limit);

    @Select("SELECT t.id AS toolId, t.name AS name, t.unit AS unit, "
            + "CAST(SUM(r.quantity) AS DECIMAL(20,2)) AS rentCount, "
            + "CAST(SUM((DATEDIFF(r.end_time, r.start_time) + 1) * r.quantity) AS DECIMAL(20,2)) AS rentDays "
            + "FROM rentals r JOIN tools t ON t.id = r.tool_id "
            + "WHERE r.status = 'APPROVED' AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end} "
            + "GROUP BY t.id, t.name, t.unit "
            + "ORDER BY rentDays DESC, rentCount DESC, t.id ASC LIMIT #{limit}")
    List<ToolRankVO> selectToolRank(@Param("start") Date start, @Param("end") Date end,
            @Param("limit") int limit);

    @Select("<script>" + FARMER_PROFIT_BASE
            + "<if test='keyword != null and keyword != \"\"'>AND (u.name LIKE CONCAT('%', #{keyword}, '%') "
            + "OR u.phone LIKE CONCAT('%', #{keyword}, '%'))</if> "
            + "ORDER BY netProfit DESC, u.id ASC</script>")
    List<FarmerProfitVO> selectFarmerProfits(@Param("start") Date start, @Param("end") Date end,
            @Param("keyword") String keyword);

    @Select(FARMER_PROFIT_BASE + "AND u.id = #{farmerId}")
    FarmerProfitVO selectFarmerProfit(@Param("farmerId") Long farmerId,
            @Param("start") Date start, @Param("end") Date end);

    @Select("SELECT id AS id, variety_name AS itemName, weight AS quantity, '公斤' AS unit, "
            + "total_amount AS amount, purchase_time AS time, remark AS note "
            + "FROM produce_purchase WHERE user_id = #{farmerId} "
            + "AND purchase_time BETWEEN #{start} AND #{end} ORDER BY purchase_time DESC, id DESC")
    List<ProfitItemVO> selectPurchaseItems(@Param("farmerId") Long farmerId,
            @Param("start") Date start, @Param("end") Date end);

    @Select("SELECT r.id AS id, p.name AS itemName, r.quantity AS quantity, p.unit AS unit, "
            + RESERVATION_AMOUNT + " AS amount, COALESCE(r.review_time, r.create_time) AS time, "
            + "r.review_comment AS note FROM reservations r JOIN products p ON p.id = r.product_id "
            + "WHERE r.user_id = #{farmerId} AND r.status = 'APPROVED' "
            + "AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end} "
            + "ORDER BY time DESC, r.id DESC")
    List<ProfitItemVO> selectReservationItems(@Param("farmerId") Long farmerId,
            @Param("start") Date start, @Param("end") Date end);

    @Select("SELECT r.id AS id, t.name AS itemName, r.quantity AS quantity, t.unit AS unit, "
            + RENTAL_AMOUNT + " AS amount, COALESCE(r.review_time, r.create_time) AS time, "
            + "CONCAT(DATE_FORMAT(r.start_time, '%Y-%m-%d'), ' 至 ', DATE_FORMAT(r.end_time, '%Y-%m-%d')) AS note "
            + "FROM rentals r JOIN tools t ON t.id = r.tool_id "
            + "WHERE r.user_id = #{farmerId} AND r.status = 'APPROVED' "
            + "AND COALESCE(r.review_time, r.create_time) BETWEEN #{start} AND #{end} "
            + "ORDER BY time DESC, r.id DESC")
    List<ProfitItemVO> selectRentalItems(@Param("farmerId") Long farmerId,
            @Param("start") Date start, @Param("end") Date end);

    @Select("SELECT id AS id, '救助金发放' AS itemName, NULL AS quantity, NULL AS unit, "
            + "amount AS amount, grant_time AS time, reason AS note "
            + "FROM relief_fund WHERE user_id = #{farmerId} "
            + "AND grant_time BETWEEN #{start} AND #{end} ORDER BY grant_time DESC, id DESC")
    List<ProfitItemVO> selectReliefItems(@Param("farmerId") Long farmerId,
            @Param("start") Date start, @Param("end") Date end);

    @Select("SELECT t.month AS month, SUM(t.value) AS value FROM ("
            + "SELECT MONTH(COALESCE(r.review_time, r.create_time)) AS month, "
            + RESERVATION_AMOUNT + " AS value FROM reservations r JOIN products p ON p.id = r.product_id "
            + "WHERE r.status = 'APPROVED' AND YEAR(COALESCE(r.review_time, r.create_time)) = #{year} "
            + "UNION ALL "
            + "SELECT MONTH(COALESCE(r.review_time, r.create_time)), " + RENTAL_AMOUNT
            + " FROM rentals r JOIN tools t ON t.id = r.tool_id "
            + "WHERE r.status = 'APPROVED' AND YEAR(COALESCE(r.review_time, r.create_time)) = #{year}"
            + ") t GROUP BY t.month")
    List<MonthValueVO> selectMonthlyIncome(@Param("year") int year);

    @Select("SELECT t.month AS month, SUM(t.value) AS value FROM ("
            + "SELECT MONTH(purchase_time) AS month, total_amount AS value FROM produce_purchase "
            + "WHERE YEAR(purchase_time) = #{year} "
            + "UNION ALL "
            + "SELECT MONTH(grant_time), amount FROM relief_fund WHERE YEAR(grant_time) = #{year}"
            + ") t GROUP BY t.month")
    List<MonthValueVO> selectMonthlyExpense(@Param("year") int year);

    @Select("SELECT t.month AS month, SUM(t.value) AS value FROM ("
            + "SELECT MONTH(COALESCE(r.review_time, r.create_time)) AS month, 1 AS value "
            + "FROM reservations r WHERE r.status = 'APPROVED' "
            + "AND YEAR(COALESCE(r.review_time, r.create_time)) = #{year} "
            + "UNION ALL "
            + "SELECT MONTH(COALESCE(r.review_time, r.create_time)), 1 FROM rentals r "
            + "WHERE r.status = 'APPROVED' AND YEAR(COALESCE(r.review_time, r.create_time)) = #{year}"
            + ") t GROUP BY t.month")
    List<MonthValueVO> selectMonthlyOrderCount(@Param("year") int year);
}
