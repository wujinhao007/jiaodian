package com.jiaodian.jiaodian.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.ReservationRequest;
import com.jiaodian.jiaodian.dto.ReviewRequest;
import com.jiaodian.jiaodian.entity.Product;
import com.jiaodian.jiaodian.entity.Reservation;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.ProductMapper;
import com.jiaodian.jiaodian.mapper.ReservationMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;
import com.jiaodian.jiaodian.vo.ReservationVO;

/** 农资预定业务层；负责预定创建、本人查询和管理员审核流程。 */
@Service
public class ReservationService {
    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ProductMapper productMapper;

    /**
     * 创建农资预定；使用 JWT 用户 ID，记录商品、数量、创建时间并设为待审核。
     *
     * @param userId 提交预定的登录用户 ID
     * @param req 商品 ID 和预定数量
     * @return 已插入 reservations 表的预定对象
     */
    @Transactional
    public Reservation create(Long userId, ReservationRequest req) {
        if (req == null || req.getProductId() == null
                || req.getQuantity() == null || req.getQuantity() <= 0) {
            throw new BusinessException(400, "农资和预定数量必须有效");
        }

        int reserved = productMapper.reserveStock(req.getProductId(), req.getQuantity());
        if (reserved == 0) {
            if (productMapper.selectById(req.getProductId()) == null) {
                throw new BusinessException(404, "农资不存在");
            }
            throw new BusinessException(409, "农资库存不足");
        }

        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setProductId(req.getProductId());
        reservation.setQuantity(req.getQuantity());
        reservation.setCreateTime(new Date());
        reservation.setStatus("PENDING");
        reservationMapper.insert(reservation);
        return reservation;
    }

    /**
     * 管理员审核农资预定；先校验权限和记录存在性，再校验状态白名单并更新。
     *
     * @param userId 发起审核的登录用户 ID
     * @param id 待审核预定 ID
     * @param req 审核状态，只能是 APPROVED 或 REJECTED
     * @return 更新后的预定
     * @throws BusinessException 非管理员、记录不存在或状态不合法时抛出
     */
    @Transactional
    public Reservation review(Long userId, Long id, ReviewRequest req) {
        requireAdmin(userId);

        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(404, "预约不存在");
        }

        String status = req == null ? null : req.getStatus();
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new BusinessException(400, "非法的审核状态");
        }
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new BusinessException(409, "该预约已审核，不能重复审核");
        }
        String comment = req.getComment() == null ? null : req.getComment().trim();
        if ("REJECTED".equals(status) && (comment == null || comment.isEmpty())) {
            throw new BusinessException(400, "拒绝预定时必须填写原因");
        }
        Date reviewTime = new Date();
        if (reservationMapper.updatePendingStatus(id, status, userId, comment, reviewTime) == 0) {
            throw new BusinessException(409, "该预约已被其他管理员审核");
        }
        if ("REJECTED".equals(status)
                && productMapper.restoreStock(reservation.getProductId(), reservation.getQuantity()) == 0) {
            throw new BusinessException(409, "恢复农资库存失败");
        }

        reservation.setStatus(status);
        reservation.setReviewerId(userId);
        reservation.setReviewComment(comment);
        reservation.setReviewTime(reviewTime);
        return reservation;
    }

    /**
     * 查询待审核预定并关联用户及农资名称，转换成前端审核列表使用的 VO。
     *
     * @param userId 发起查询的登录用户 ID，必须是管理员
     * @return 所有 PENDING 预定的展示数据
     * @throws BusinessException 操作者不是管理员时抛出 403
     */
    public List<ReservationVO> listPending(Long userId) {
        requireAdmin(userId);

        QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
        wrapper.eq("status", "PENDING");
        List<Reservation> reservations = reservationMapper.selectList(wrapper);
        List<ReservationVO> result = new ArrayList<>();

        for (Reservation reservation : reservations) {
            ReservationVO vo = new ReservationVO();
            vo.setId(reservation.getId());
            vo.setQuantity(reservation.getQuantity());
            vo.setStatus(reservation.getStatus());
            vo.setCreateTime(reservation.getCreateTime());
            vo.setReviewComment(reservation.getReviewComment());
            vo.setReviewTime(reservation.getReviewTime());

            User user = userMapper.selectById(reservation.getUserId());
            vo.setUserName(user != null ? user.getName() : "未知");

            Product product = productMapper.selectById(reservation.getProductId());
            vo.setProductName(product != null ? product.getName() : "未知");

            result.add(vo);
        }
        return result;
    }

    /**
     * 查询指定用户自己的预定；用户 ID 来自已验证的 JWT，不需要管理员权限。
     *
     * @param userId 当前登录用户 ID
     * @return user_id 与指定用户一致并包含农资名称的预定列表
     */
    public List<ReservationVO> listMine(Long userId) {
        QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        List<Reservation> reservations = reservationMapper.selectList(wrapper);
        List<ReservationVO> result = new ArrayList<>();

        for (Reservation reservation : reservations) {
            ReservationVO vo = new ReservationVO();
            vo.setId(reservation.getId());
            vo.setQuantity(reservation.getQuantity());
            vo.setStatus(reservation.getStatus());
            vo.setCreateTime(reservation.getCreateTime());
            vo.setReviewComment(reservation.getReviewComment());
            vo.setReviewTime(reservation.getReviewTime());

            Product product = productMapper.selectById(reservation.getProductId());
            vo.setProductName(product != null ? product.getName() : "未知");

            result.add(vo);
        }
        return result;
    }

    /**
     * 验证管理员角色，供预定审核及待审核列表查询复用。
     *
     * @param userId 待验证的用户 ID
     * @throws BusinessException 用户不存在或角色不是 ADMIN 时抛出 403
     */
    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "无权审核预约");
        }
    }
}
