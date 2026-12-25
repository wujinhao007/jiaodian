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
import com.jiaodian.jiaodian.dto.RentalRequest;
import com.jiaodian.jiaodian.dto.ReviewRequest;
import com.jiaodian.jiaodian.entity.Rental;
import com.jiaodian.jiaodian.service.RentalService;
import com.jiaodian.jiaodian.vo.RentalVO;

/** 农具租借模块 HTTP 入口；参数绑定后委托 RentalService 执行业务。 */
@RestController
public class RentalController {
    @Autowired
    private RentalService rentalService;

    /**
     * 提交农具租借申请；userId 来自 JWT 请求属性，租借字段来自 JSON 请求体。
     *
     * @param userId 当前登录用户 ID
     * @param request 农具 ID、数量及借还时间
     * @return 新建的待审核租借单
     */
    @PostMapping("/rentals")
    public Result<Rental> create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody RentalRequest request) {
        return Result.success(rentalService.create(userId, request));
    }

    /**
     * 管理员待审核租借列表 API；Service 会检查管理员权限并补充用户、农具名称。
     *
     * @param userId 当前登录用户 ID
     * @return 关联显示名称后的待审核租借单列表
     */
    @GetMapping("/rentals/pending")
    public Result<List<RentalVO>> listPending(@RequestAttribute("userId") Long userId) {
        return Result.success(rentalService.listPending(userId));
    }

    /**
     * 查询当前用户自己的租借单；用户 ID 来自已验证的 JWT 请求属性。
     *
     * @param userId 当前登录用户 ID
     * @return 该用户的租借展示列表
     */
    @GetMapping("/rentals/mine")
    public Result<List<RentalVO>> listMine(@RequestAttribute("userId") Long userId) {
        return Result.success(rentalService.listMine(userId));
    }

    /**
     * 审核单个租借申请；Service 负责管理员鉴权、状态白名单校验和更新。
     *
     * @param userId 当前登录用户 ID
     * @param id 路径中的租借单 ID
     * @param request 审核结果，只允许 APPROVED 或 REJECTED
     * @return 更新后的租借单
     */
    @PutMapping("/rentals/{id}/review")
    public Result<Rental> review(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request) {
        return Result.success(rentalService.review(userId, id, request));
    }
}
