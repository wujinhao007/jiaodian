package com.jiaodian.jiaodian.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.dto.ReservationRequest;
import com.jiaodian.jiaodian.dto.ReviewRequest;
import com.jiaodian.jiaodian.entity.Reservation;
import com.jiaodian.jiaodian.service.ReservationService;
import com.jiaodian.jiaodian.vo.ReservationVO;

/** 农资预定模块 HTTP 入口；负责预定创建、本人查询和管理员审核请求绑定。 */
@RestController
public class ReservationController {
    @Autowired
    private ReservationService reservationService;

    /**
     * 创建农资预定；用户身份取自 JWT，商品和数量由请求体提供。
     *
     * @param userId 当前登录用户 ID
     * @param request 商品 ID 和预定数量
     * @return 新建的预定记录
     */
    @PostMapping("/reservations")
    public Result<Reservation> create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody ReservationRequest request) {
        return Result.success(reservationService.create(userId, request));
    }

    /**
     * 管理员待审核预定 API；返回的 VO 已由 Service 补充用户和商品名称。
     *
     * @param userId 当前登录用户 ID
     * @return 待审核预定展示列表
     */
    @GetMapping("/reservations/pending")
    public Result<List<ReservationVO>> listPending(@RequestAttribute("userId") Long userId) {
        return Result.success(reservationService.listPending(userId));
    }

    /**
     * 查询当前用户自己的预定；用户 ID 来自已验证的 JWT 请求属性。
     *
     * @param userId 当前登录用户 ID
     * @return 该用户的预定展示数据
     */
    @GetMapping("/reservations/mine")
    public Result<List<ReservationVO>> listMine(@RequestAttribute("userId") Long userId) {
        return Result.success(reservationService.listMine(userId));
    }

    /**
     * 管理员审核指定预定；具体鉴权、状态检查及持久化由 Service 完成。
     *
     * @param userId 当前登录用户 ID
     * @param id 路径中的预定 ID
     * @param request 审核状态，只允许 APPROVED 或 REJECTED
     * @return 更新后的预定记录
     */
    @PutMapping("/reservations/{id}/review")
    public Result<Reservation> review(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request) {
        return Result.success(reservationService.review(userId, id, request));
    }
}
