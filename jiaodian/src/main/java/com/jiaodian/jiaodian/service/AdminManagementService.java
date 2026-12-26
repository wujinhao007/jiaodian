package com.jiaodian.jiaodian.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.AdminManagementMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;
import com.jiaodian.jiaodian.vo.FarmerActivityVO;
import com.jiaodian.jiaodian.vo.FarmerTransactionVO;

/** 管理员农户资料和已审核业务汇总。 */
@Service
public class AdminManagementService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private AdminManagementMapper adminManagementMapper;

    public List<User> listFarmers(Long userId) {
        requireAdmin(userId);
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("role", "FARMER").orderByAsc("id");
        return userMapper.selectList(wrapper);
    }

    public FarmerActivityVO getFarmerActivity(Long userId, Long farmerId) {
        requireAdmin(userId);
        User farmer = userMapper.selectById(farmerId);
        if (farmer == null || !"FARMER".equals(farmer.getRole())) {
            throw new BusinessException(404, "农户不存在");
        }

        FarmerActivityVO activity = new FarmerActivityVO();
        activity.setFarmer(farmer);
        activity.setTransactions(
                adminManagementMapper.selectTransactionsByFarmer(farmerId));
        return activity;
    }

    public List<FarmerTransactionVO> listCompletedTransactions(Long userId) {
        requireAdmin(userId);
        return adminManagementMapper.selectCompletedTransactions();
    }

    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "需要管理员权限");
        }
    }
}
