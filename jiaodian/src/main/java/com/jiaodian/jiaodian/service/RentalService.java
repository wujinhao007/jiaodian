package com.jiaodian.jiaodian.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.RentalRequest;
import com.jiaodian.jiaodian.dto.ReviewRequest;
import com.jiaodian.jiaodian.entity.Rental;
import com.jiaodian.jiaodian.entity.Tool;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.RentalMapper;
import com.jiaodian.jiaodian.mapper.ToolMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;
import com.jiaodian.jiaodian.vo.RentalVO;

/** 农具租借业务层；负责创建申请、管理员审核和待审核列表组装。 */
@Service
public class RentalService {
    @Autowired
    private RentalMapper rentalMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ToolMapper toolMapper;

    /**
     * 创建农具租借申请；用户身份取自 JWT，租期和工具信息取自请求 DTO，初始状态为 PENDING。
     *
     * @param userId 发起申请的登录用户 ID
     * @param req 农具 ID、数量、开始时间和结束时间
     * @return 插入 rentals 表后的租借单
     */
    @Transactional
    public Rental create(Long userId, RentalRequest req) {
        if (req == null || req.getToolId() == null
                || req.getQuantity() == null || req.getQuantity() <= 0
                || req.getStartTime() == null || req.getEndTime() == null
                || !req.getEndTime().after(req.getStartTime())) {
            throw new BusinessException(400, "租借信息或租赁时间范围无效");
        }

        Tool tool = toolMapper.selectByIdForUpdate(req.getToolId());
        if (tool == null) {
            throw new BusinessException(404, "农具不存在");
        }
        long reservedQuantity = rentalMapper.sumReservedQuantity(
                req.getToolId(), req.getStartTime(), req.getEndTime());
        if (tool.getStock() == null || reservedQuantity + req.getQuantity() > tool.getStock()) {
            throw new BusinessException(409, "该租期内农具库存不足");
        }

        Rental rental = new Rental();
        rental.setUserId(userId);
        rental.setToolId(req.getToolId());
        rental.setQuantity(req.getQuantity());
        rental.setStartTime(req.getStartTime());
        rental.setEndTime(req.getEndTime());
        rental.setCreateTime(new Date());
        rental.setStatus("PENDING");
        rentalMapper.insert(rental);
        return rental;
    }

    /**
     * 审核租借申请；按鉴权、查单、白名单校验、更新状态的顺序执行。
     *
     * @param userId 发起审核的登录用户 ID
     * @param id 待审核租借单 ID
     * @param req 审核状态，仅接受 APPROVED 或 REJECTED
     * @return 更新后的租借单
     * @throws BusinessException 非管理员、租借单不存在或状态非法时抛出
     */
    @Transactional
    public Rental review(Long userId, Long id, ReviewRequest req) {
        requireAdmin(userId);

        Rental rental = rentalMapper.selectById(id);
        if (rental == null) {
            throw new BusinessException(404, "租借单不存在");
        }

        String status = req == null ? null : req.getStatus();
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new BusinessException(400, "非法的审核状态");
        }
        if (!"PENDING".equals(rental.getStatus())) {
            throw new BusinessException(409, "该租借单已审核，不能重复审核");
        }
        String comment = req.getComment() == null ? null : req.getComment().trim();
        if ("REJECTED".equals(status) && (comment == null || comment.isEmpty())) {
            throw new BusinessException(400, "拒绝租借时必须填写原因");
        }
        Date reviewTime = new Date();
        if (rentalMapper.updatePendingStatus(id, status, userId, comment, reviewTime) == 0) {
            throw new BusinessException(409, "该租借单已被其他管理员审核");
        }

        rental.setStatus(status);
        rental.setReviewerId(userId);
        rental.setReviewComment(comment);
        rental.setReviewTime(reviewTime);
        return rental;
    }

    /**
     * 查询管理员待审核租借单并组装展示 VO；关联用户和农具名称，缺失关联记录显示“未知”。
     *
     * @param userId 发起查询的登录用户 ID，必须是管理员
     * @return 状态为 PENDING 的租借单展示列表
     * @throws BusinessException 操作者不是管理员时抛出 403
     */
    public List<RentalVO> listPending(Long userId) {
        requireAdmin(userId);

        QueryWrapper<Rental> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "PENDING");
        List<Rental> rentals = rentalMapper.selectList(wrapper);
        List<RentalVO> result = new ArrayList<>();

        for (Rental rental : rentals) {
            RentalVO vo = new RentalVO();
            vo.setId(rental.getId());
            vo.setQuantity(rental.getQuantity());
            vo.setStartTime(rental.getStartTime());
            vo.setEndTime(rental.getEndTime());
            vo.setCreateTime(rental.getCreateTime());
            vo.setStatus(rental.getStatus());
            vo.setReviewComment(rental.getReviewComment());
            vo.setReviewTime(rental.getReviewTime());

            User user = userMapper.selectById(rental.getUserId());
            vo.setUserName(user != null ? user.getName() : "未知");

            Tool tool = toolMapper.selectById(rental.getToolId());
            vo.setToolName(tool != null ? tool.getName() : "未知");

            result.add(vo);
        }
        return result;
    }

    /**
     * 查询指定用户自己的租借单，并关联农具名称供个人租借列表展示。
     *
     * @param userId 当前登录用户 ID
     * @return user_id 与指定用户一致的租借展示列表
     */
    public List<RentalVO> listMine(Long userId) {
        QueryWrapper<Rental> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        List<Rental> rentals = rentalMapper.selectList(wrapper);
        List<RentalVO> result = new ArrayList<>();

        for (Rental rental : rentals) {
            RentalVO vo = new RentalVO();
            vo.setId(rental.getId());
            vo.setQuantity(rental.getQuantity());
            vo.setStartTime(rental.getStartTime());
            vo.setEndTime(rental.getEndTime());
            vo.setCreateTime(rental.getCreateTime());
            vo.setStatus(rental.getStatus());
            vo.setReviewComment(rental.getReviewComment());
            vo.setReviewTime(rental.getReviewTime());

            Tool tool = toolMapper.selectById(rental.getToolId());
            vo.setToolName(tool != null ? tool.getName() : "未知");

            result.add(vo);
        }
        return result;
    }

    /**
     * 验证当前用户是否为管理员，供审核和待审核列表查询共用。
     *
     * @param userId 待验证的用户 ID
     * @throws BusinessException 用户不存在或角色不是 ADMIN 时抛出 403
     */
    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "无权审核租借");
        }
    }
}
