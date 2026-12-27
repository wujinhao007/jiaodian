package com.jiaodian.jiaodian.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.dto.PurchaseRecordRequest;
import com.jiaodian.jiaodian.entity.PurchaseRecord;
import com.jiaodian.jiaodian.service.LedgerService;
import com.jiaodian.jiaodian.vo.LedgerVO;

/** 记账本模块 HTTP 入口；账单查询与收购收入录入。 */
@RestController
public class LedgerController {
    @Autowired
    private LedgerService ledgerService;

    /**
     * 查询当前用户的记账本；包含预定、租借支出与收购收入明细及合计。
     *
     * @param userId 当前登录用户 ID
     * @return 记账本数据
     */
    @GetMapping("/ledger")
    public Result<LedgerVO> getLedger(@RequestAttribute("userId") Long userId) {
        return Result.success(ledgerService.getLedger(userId));
    }

    /**
     * 录入一条农作物收购收入。
     *
     * @param userId 当前登录用户 ID
     * @param request 收购品种、数量、金额与收购时间
     * @return 已保存的收入记录
     */
    @PostMapping("/ledger/incomes")
    public Result<PurchaseRecord> createIncome(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody PurchaseRecordRequest request) {
        return Result.success(ledgerService.createIncome(userId, request));
    }

    /**
     * 删除本人录入的收购收入记录。
     *
     * @param userId 当前登录用户 ID
     * @param id 收入记录 ID
     * @return 删除的记录数
     */
    @DeleteMapping("/ledger/incomes/{id}")
    public Result<Integer> deleteIncome(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(ledgerService.deleteIncome(userId, id));
    }
}
