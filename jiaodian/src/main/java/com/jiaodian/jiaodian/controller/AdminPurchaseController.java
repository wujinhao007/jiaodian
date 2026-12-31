package com.jiaodian.jiaodian.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.dto.ProducePurchaseRequest;
import com.jiaodian.jiaodian.entity.ProducePurchase;
import com.jiaodian.jiaodian.service.ProducePurchaseService;
import com.jiaodian.jiaodian.vo.PageResultVO;
import com.jiaodian.jiaodian.vo.ProducePurchaseVO;

/** 管理员农产品收购台账接口。 */
@RestController
@RequestMapping("/admin/purchases")
public class AdminPurchaseController {
    @Autowired
    private ProducePurchaseService producePurchaseService;

    @GetMapping
    public Result<PageResultVO<ProducePurchaseVO>> list(@RequestAttribute("userId") Long userId,
            @RequestParam(required = false) Long farmerId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) String varietyName,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(producePurchaseService.list(
                userId, farmerId, startTime, endTime, varietyName, page, size));
    }

    @PostMapping
    public Result<ProducePurchase> create(@RequestAttribute("userId") Long userId,
            @Valid @RequestBody ProducePurchaseRequest request) {
        return Result.success(producePurchaseService.create(userId, request));
    }

    @PutMapping("/{id}")
    public Result<ProducePurchase> update(@RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ProducePurchaseRequest request) {
        return Result.success(producePurchaseService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId, @PathVariable Long id) {
        producePurchaseService.delete(userId, id);
        return Result.success(null);
    }
}
