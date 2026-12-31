package com.jiaodian.jiaodian.mapper;

import java.util.Date;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.ReliefFund;
import com.jiaodian.jiaodian.vo.ReliefFundVO;

/** relief_fund 表的数据访问接口；分页列表联表带出农户姓名与电话。 */
@Mapper
public interface ReliefFundMapper extends BaseMapper<ReliefFund> {
    String LIST_SELECT = "SELECT rf.id AS id, rf.user_id AS userId, "
            + "COALESCE(NULLIF(u.name, ''), u.username) AS farmerName, u.phone AS farmerPhone, "
            + "rf.amount AS amount, rf.grant_time AS grantTime, rf.reason AS reason, "
            + "rf.operator AS operator, rf.remark AS remark, rf.create_time AS createTime "
            + "FROM relief_fund rf JOIN users u ON u.id = rf.user_id WHERE 1 = 1 ";

    @Select("<script>" + LIST_SELECT
            + "<if test='farmerId != null'>AND rf.user_id = #{farmerId} </if>"
            + "<if test='startTime != null'>AND rf.grant_time &gt;= #{startTime} </if>"
            + "<if test='endTime != null'>AND rf.grant_time &lt;= #{endTime} </if>"
            + "ORDER BY rf.grant_time DESC, rf.id DESC LIMIT #{offset}, #{size}</script>")
    List<ReliefFundVO> selectPage(@Param("farmerId") Long farmerId,
            @Param("startTime") Date startTime, @Param("endTime") Date endTime,
            @Param("offset") long offset, @Param("size") long size);

    @Select("<script>SELECT COUNT(*) FROM relief_fund rf WHERE 1 = 1 "
            + "<if test='farmerId != null'>AND rf.user_id = #{farmerId} </if>"
            + "<if test='startTime != null'>AND rf.grant_time &gt;= #{startTime} </if>"
            + "<if test='endTime != null'>AND rf.grant_time &lt;= #{endTime} </if></script>")
    long countPage(@Param("farmerId") Long farmerId,
            @Param("startTime") Date startTime, @Param("endTime") Date endTime);
}
