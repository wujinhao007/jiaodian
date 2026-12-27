package com.jiaodian.jiaodian.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiaodian.jiaodian.entity.PurchaseRecord;

/** purchase_records 表的数据访问接口；基础 CRUD 由 MyBatis-Plus 提供。 */
@Mapper
public interface PurchaseRecordMapper extends BaseMapper<PurchaseRecord> {
}
