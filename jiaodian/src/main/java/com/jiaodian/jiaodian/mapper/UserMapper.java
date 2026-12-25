package com.jiaodian.jiaodian.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.User;

/**
 * users 表的数据访问接口；继承 MyBatis-Plus 的通用用户 CRUD 操作。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}
