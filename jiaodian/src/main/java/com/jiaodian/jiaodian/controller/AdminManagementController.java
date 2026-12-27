package com.jiaodian.jiaodian.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.dto.CompletionRequest;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.service.AdminManagementService;
import com.jiaodian.jiaodian.vo.FarmerActivityVO;
import com.jiaodian.jiaodian.vo.FarmerTransactionVO;

/** 管理员农户名册、农户业务明细和已审核业务汇总接口。 */
@RestController
public class AdminManagementController {
    @Autowired
    private AdminManagementService adminManagementService;

    @GetMapping("/admin/farmers")
    public Result<List<User>> listFarmers(@RequestAttribute("userId") Long userId) {
        return Result.success(adminManagementService.listFarmers(userId));
    }

    @GetMapping("/admin/farmers/{farmerId}/transactions")
    public Result<FarmerActivityVO> getFarmerActivity(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long farmerId) {
        return Result.success(adminManagementService.getFarmerActivity(userId, farmerId));
    }

    @GetMapping("/admin/transactions")
    public Result<List<FarmerTransactionVO>> listCompletedTransactions(
            @RequestAttribute("userId") Long userId) {
        return Result.success(adminManagementService.listCompletedTransactions(userId));
    }

    @PutMapping("/admin/transactions/{recordType}/{id}/completion")
    public Result<Void> updateCompletion(
            @RequestAttribute("userId") Long userId,
            @PathVariable String recordType,
            @PathVariable Long id,
            @Valid @RequestBody CompletionRequest request) {
        adminManagementService.updateCompletion(
                userId, recordType, id, request.getCompleted());
        return Result.success(null);
    }
}
