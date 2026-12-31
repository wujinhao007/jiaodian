package com.jiaodian.jiaodian.service;

import java.math.RoundingMode;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.ProducePurchaseRequest;
import com.jiaodian.jiaodian.entity.ProducePurchase;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.ProducePurchaseMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;
import com.jiaodian.jiaodian.util.DateRangeUtil;
import com.jiaodian.jiaodian.vo.PageResultVO;
import com.jiaodian.jiaodian.vo.ProducePurchaseVO;

/** 农产品收购台账业务层，供管理员维护合作社向农户收购的流水。 */
@Service
public class ProducePurchaseService {
    @Autowired
    private ProducePurchaseMapper producePurchaseMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 收购记录分页列表，支持农户、时间与品种筛选。
     *
     * @param userId 当前登录管理员 ID
     * @param farmerId 农户 ID 筛选，可空
     * @param startTime 收购时间起点，可空
     * @param endTime 收购时间终点，可空
     * @param varietyName 品种名称模糊筛选，可空
     * @param page 页码，从 1 开始
     * @param size 每页条数
     * @return 分页后的收购记录
     */
    public PageResultVO<ProducePurchaseVO> list(Long userId, Long farmerId, String startTime,
            String endTime, String varietyName, int page, int size) {
        requireAdmin(userId);
        Date start = DateRangeUtil.parse(startTime, false);
        Date end = DateRangeUtil.parse(endTime, true);
        String variety = varietyName == null || varietyName.isBlank() ? null : varietyName.trim();
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        long offset = (long) (safePage - 1) * safeSize;
        long total = producePurchaseMapper.countPage(farmerId, start, end, variety);
        return new PageResultVO<>(total,
                producePurchaseMapper.selectPage(farmerId, start, end, variety, offset, safeSize));
    }

    /**
     * 新增收购记录，总金额按重量乘以单价自动计算并保留两位小数。
     *
     * @param userId 当前登录管理员 ID
     * @param req 收购信息
     * @return 新增后的记录
     */
    @Transactional
    public ProducePurchase create(Long userId, ProducePurchaseRequest req) {
        requireAdmin(userId);
        requireFarmer(req.getUserId());

        ProducePurchase record = new ProducePurchase();
        record.setUserId(req.getUserId());
        applyFields(record, req);
        Date now = new Date();
        record.setCreateTime(now);
        record.setUpdateTime(now);
        producePurchaseMapper.insert(record);
        return record;
    }

    /**
     * 编辑收购记录，重新计算总金额。
     *
     * @param userId 当前登录管理员 ID
     * @param id 记录 ID
     * @param req 收购信息
     * @return 更新后的记录
     */
    @Transactional
    public ProducePurchase update(Long userId, Long id, ProducePurchaseRequest req) {
        requireAdmin(userId);
        ProducePurchase record = producePurchaseMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(404, "收购记录不存在");
        }
        requireFarmer(req.getUserId());
        record.setUserId(req.getUserId());
        applyFields(record, req);
        record.setUpdateTime(new Date());
        producePurchaseMapper.updateById(record);
        return record;
    }

    /**
     * 删除收购记录。
     *
     * @param userId 当前登录管理员 ID
     * @param id 记录 ID
     */
    @Transactional
    public void delete(Long userId, Long id) {
        requireAdmin(userId);
        if (producePurchaseMapper.deleteById(id) == 0) {
            throw new BusinessException(404, "收购记录不存在");
        }
    }

    private void applyFields(ProducePurchase record, ProducePurchaseRequest req) {
        record.setVarietyName(req.getVarietyName().trim());
        record.setWeight(req.getWeight().setScale(2, RoundingMode.HALF_UP));
        record.setUnitPrice(req.getUnitPrice().setScale(2, RoundingMode.HALF_UP));
        record.setTotalAmount(record.getWeight().multiply(record.getUnitPrice())
                .setScale(2, RoundingMode.HALF_UP));
        record.setPurchaseTime(req.getPurchaseTime());
        record.setOperator(trimToNull(req.getOperator()));
        record.setRemark(trimToNull(req.getRemark()));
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
