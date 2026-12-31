package com.jiaodian.jiaodian.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.ReliefFundRequest;
import com.jiaodian.jiaodian.entity.ReliefFund;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.ReliefFundMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;
import com.jiaodian.jiaodian.util.DateRangeUtil;
import com.jiaodian.jiaodian.vo.PageResultVO;
import com.jiaodian.jiaodian.vo.ReliefFundVO;

/** 救助金发放业务层，供管理员维护向农户发放的救助金流水。 */
@Service
public class ReliefFundService {
    @Autowired
    private ReliefFundMapper reliefFundMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 救助金发放记录分页列表，支持农户与时间筛选。
     *
     * @param userId 当前登录管理员 ID
     * @param farmerId 农户 ID 筛选，可空
     * @param startTime 发放时间起点，可空
     * @param endTime 发放时间终点，可空
     * @param page 页码，从 1 开始
     * @param size 每页条数
     * @return 分页后的发放记录
     */
    public PageResultVO<ReliefFundVO> list(Long userId, Long farmerId, String startTime,
            String endTime, int page, int size) {
        requireAdmin(userId);
        Date start = DateRangeUtil.parse(startTime, false);
        Date end = DateRangeUtil.parse(endTime, true);
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        long offset = (long) (safePage - 1) * safeSize;
        long total = reliefFundMapper.countPage(farmerId, start, end);
        return new PageResultVO<>(total,
                reliefFundMapper.selectPage(farmerId, start, end, offset, safeSize));
    }

    /**
     * 新增救助金发放记录。
     *
     * @param userId 当前登录管理员 ID
     * @param req 发放信息
     * @return 新增后的记录
     */
    @Transactional
    public ReliefFund create(Long userId, ReliefFundRequest req) {
        requireAdmin(userId);
        requireFarmer(req.getUserId());

        ReliefFund record = new ReliefFund();
        record.setUserId(req.getUserId());
        record.setAmount(req.getAmount().setScale(2, RoundingMode.HALF_UP));
        record.setGrantTime(req.getGrantTime());
        record.setReason(trimToNull(req.getReason()));
        record.setOperator(trimToNull(req.getOperator()));
        record.setRemark(trimToNull(req.getRemark()));
        Date now = new Date();
        record.setCreateTime(now);
        record.setUpdateTime(now);
        reliefFundMapper.insert(record);
        return record;
    }

    /**
     * 删除救助金发放记录。
     *
     * @param userId 当前登录管理员 ID
     * @param id 记录 ID
     */
    @Transactional
    public void delete(Long userId, Long id) {
        requireAdmin(userId);
        if (reliefFundMapper.deleteById(id) == 0) {
            throw new BusinessException(404, "救助金记录不存在");
        }
    }

    private void requireFarmer(Long farmerId) {
        User farmer = userMapper.selectById(farmerId);
        if (farmer == null || !"FARMER".equals(farmer.getRole())) {
            throw new BusinessException(404, "农户不存在");
        }
    }

    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "需要管理员权限");
        }
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
