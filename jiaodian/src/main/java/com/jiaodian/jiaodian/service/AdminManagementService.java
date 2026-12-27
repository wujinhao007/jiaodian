package com.jiaodian.jiaodian.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.AdminManagementMapper;
import com.jiaodian.jiaodian.mapper.RentalMapper;
import com.jiaodian.jiaodian.mapper.ReservationMapper;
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
    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private RentalMapper rentalMapper;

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

    /**
     * 将农资预定或农具租借标记为已完成或未完成。
     *
     * @param userId 发起修改的登录用户 ID，必须是管理员
     * @param recordType 业务类型，products 表示农资预定，tools 表示农具租借
     * @param id 对应记录 ID
     * @param completed 是否已完成
     * @throws BusinessException 非管理员、业务类型未知或记录不存在时抛出
     */
    @Transactional
    public void updateCompletion(Long userId, String recordType, Long id, boolean completed) {
        requireAdmin(userId);
        int updated;
        if ("products".equals(recordType)) {
            updated = reservationMapper.updateCompletion(id, completed);
        } else if ("tools".equals(recordType)) {
            updated = rentalMapper.updateCompletion(id, completed);
        } else {
            throw new BusinessException(400, "未知的业务类型");
        }
        if (updated == 0) {
            throw new BusinessException(404, "业务记录不存在");
        }
    }

    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "需要管理员权限");
        }
    }
}
