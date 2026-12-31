package com.jiaodian.jiaodian.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.dto.ReliefFundRequest;
import com.jiaodian.jiaodian.entity.ReliefFund;
import com.jiaodian.jiaodian.service.ReliefFundService;
import com.jiaodian.jiaodian.vo.PageResultVO;
import com.jiaodian.jiaodian.vo.ReliefFundVO;

/** 管理员救助金发放台账接口。 */
@RestController
@RequestMapping("/admin/relief-fund")
public class AdminReliefFundController {
    @Autowired
    private ReliefFundService reliefFundService;

    @GetMapping
    public Result<PageResultVO<ReliefFundVO>> list(@RequestAttribute("userId") Long userId,
            @RequestParam(required = false) Long farmerId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(reliefFundService.list(userId, farmerId, startTime, endTime, page, size));
    }

    @PostMapping
    public Result<ReliefFund> create(@RequestAttribute("userId") Long userId,
            @Valid @RequestBody ReliefFundRequest request) {
        return Result.success(reliefFundService.create(userId, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute("userId") Long userId, @PathVariable Long id) {
        reliefFundService.delete(userId, id);
        return Result.success(null);
    }
}
