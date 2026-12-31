package com.jiaodian.jiaodian.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.ProducePurchase;
import com.jiaodian.jiaodian.vo.ProducePurchaseVO;

/** produce_purchase 表的数据访问接口；分页列表联表带出农户姓名与电话。 */
@Mapper
public interface ProducePurchaseMapper extends BaseMapper<ProducePurchase> {
    String LIST_SELECT = "SELECT pp.id AS id, pp.user_id AS userId, "
            + "COALESCE(NULLIF(u.name, ''), u.username) AS farmerName, u.phone AS farmerPhone, "
            + "pp.variety_name AS varietyName, pp.weight AS weight, pp.unit_price AS unitPrice, "
            + "pp.total_amount AS totalAmount, pp.purchase_time AS purchaseTime, "
            + "pp.operator AS operator, pp.remark AS remark, pp.create_time AS createTime "
            + "FROM produce_purchase pp JOIN users u ON u.id = pp.user_id WHERE 1 = 1 ";

    String LIST_FILTER = "<if test='farmerId != null'>AND pp.user_id = #{farmerId} </if>"
            + "<if test='startTime != null'>AND pp.purchase_time &gt;= #{startTime} </if>"
            + "<if test='endTime != null'>AND pp.purchase_time &lt;= #{endTime} </if>"
            + "<if test='varietyName != null and varietyName != \"\"'>"
            + "AND pp.variety_name LIKE CONCAT('%', #{varietyName}, '%') </if>";

    @Select("<script>" + LIST_SELECT + LIST_FILTER
            + "ORDER BY pp.purchase_time DESC, pp.id DESC LIMIT #{offset}, #{size}</script>")
    List<ProducePurchaseVO> selectPage(@Param("farmerId") Long farmerId,
            @Param("startTime") Date startTime, @Param("endTime") Date endTime,
            @Param("varietyName") String varietyName,
            @Param("offset") long offset, @Param("size") long size);

    @Select("<script>SELECT COUNT(*) FROM produce_purchase pp WHERE 1 = 1 "
            + "<if test='farmerId != null'>AND pp.user_id = #{farmerId} </if>"
            + "<if test='startTime != null'>AND pp.purchase_time &gt;= #{startTime} </if>"
            + "<if test='endTime != null'>AND pp.purchase_time &lt;= #{endTime} </if>"
            + "<if test='varietyName != null and varietyName != \"\"'>"
            + "AND pp.variety_name LIKE CONCAT('%', #{varietyName}, '%') </if></script>")
    long countPage(@Param("farmerId") Long farmerId,
            @Param("startTime") Date startTime, @Param("endTime") Date endTime,
            @Param("varietyName") String varietyName);
}
