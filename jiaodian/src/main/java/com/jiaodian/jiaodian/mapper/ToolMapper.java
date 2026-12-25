package com.jiaodian.jiaodian.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.Tool;

/**
 * tools 表的数据访问接口；基本数据操作由 MyBatis-Plus BaseMapper 生成。
 */
@Mapper
public interface ToolMapper extends BaseMapper<Tool> {
    @Select("SELECT * FROM tools WHERE id = #{id} FOR UPDATE")
    Tool selectByIdForUpdate(@Param("id") Long id);
}
