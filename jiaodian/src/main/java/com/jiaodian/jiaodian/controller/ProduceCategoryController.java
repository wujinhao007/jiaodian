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
import com.jiaodian.jiaodian.dto.ProduceCategoryRequest;
import com.jiaodian.jiaodian.entity.ProduceCategory;
import com.jiaodian.jiaodian.service.ProduceCategoryService;

/** 产品中心品类目录 API。 */
@RestController
public class ProduceCategoryController {
    @Autowired
    private ProduceCategoryService produceCategoryService;

    @GetMapping("/produce-categories")
    public Result<List<ProduceCategory>> list() {
        return Result.success(produceCategoryService.list());
    }

    @GetMapping("/produce-categories/{slug}")
    public Result<ProduceCategory> getBySlug(@PathVariable String slug) {
        return Result.success(produceCategoryService.getBySlug(slug));
    }

    @PostMapping("/produce-categories")
    public Result<ProduceCategory> create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody ProduceCategoryRequest request) {
        return Result.success(produceCategoryService.create(userId, request));
    }

    @PutMapping("/produce-categories/{id}")
    public Result<ProduceCategory> update(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ProduceCategoryRequest request) {
        return Result.success(produceCategoryService.update(userId, id, request));
    }

    @DeleteMapping("/produce-categories/{id}")
    public Result<Integer> delete(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(produceCategoryService.delete(userId, id));
    }
}
