package com.jiaodian.jiaodian.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.dto.ProduceVarietyRequest;
import com.jiaodian.jiaodian.entity.ProduceVariety;
import com.jiaodian.jiaodian.service.ProduceVarietyService;

/** 产品中心品种明细 API。 */
@RestController
public class ProduceVarietyController {
    @Autowired
    private ProduceVarietyService produceVarietyService;

    @GetMapping("/produce-categories/{slug}/varieties")
    public Result<List<ProduceVariety>> listByCategory(@PathVariable String slug) {
        return Result.success(produceVarietyService.listByCategorySlug(slug));
    }

    @GetMapping("/produce-varieties/{id}")
    public Result<ProduceVariety> get(@PathVariable Long id) {
        return Result.success(produceVarietyService.getById(id));
    }

    @PostMapping("/produce-varieties")
    public Result<ProduceVariety> create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody ProduceVarietyRequest request) {
        return Result.success(produceVarietyService.create(userId, request));
    }

    @PutMapping("/produce-varieties/{id}")
    public Result<ProduceVariety> update(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ProduceVarietyRequest request) {
        return Result.success(produceVarietyService.update(userId, id, request));
    }

    @DeleteMapping("/produce-varieties/{id}")
    public Result<Integer> delete(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(produceVarietyService.delete(userId, id));
    }
}
