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
import com.jiaodian.jiaodian.dto.MemoRequest;
import com.jiaodian.jiaodian.entity.Memo;
import com.jiaodian.jiaodian.service.MemoService;

/** 备忘录模块 HTTP 入口；仅操作当前登录用户自己的备忘。 */
@RestController
public class MemoController {
    @Autowired
    private MemoService memoService;

    /**
     * 查询当前用户的备忘列表。
     *
     * @param userId 当前登录用户 ID
     * @return 备忘列表
     */
    @GetMapping("/memos")
    public Result<List<Memo>> listMine(@RequestAttribute("userId") Long userId) {
        return Result.success(memoService.listMine(userId));
    }

    /**
     * 新增备忘。
     *
     * @param userId 当前登录用户 ID
     * @param request 备忘内容
     * @return 已保存的备忘
     */
    @PostMapping("/memos")
    public Result<Memo> create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody MemoRequest request) {
        return Result.success(memoService.create(userId, request));
    }

    /**
     * 修改本人备忘。
     *
     * @param userId 当前登录用户 ID
     * @param id 备忘 ID
     * @param request 新的备忘内容
     * @return 修改后的备忘
     */
    @PutMapping("/memos/{id}")
    public Result<Memo> update(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody MemoRequest request) {
        return Result.success(memoService.update(userId, id, request));
    }

    /**
     * 删除本人备忘。
     *
     * @param userId 当前登录用户 ID
     * @param id 备忘 ID
     * @return 删除的记录数
     */
    @DeleteMapping("/memos/{id}")
    public Result<Integer> delete(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(memoService.delete(userId, id));
    }
}
