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
import com.jiaodian.jiaodian.dto.ToolRequest;
import com.jiaodian.jiaodian.entity.Tool;
import com.jiaodian.jiaodian.service.ToolService;

/** 农具模块 HTTP 入口；浏览和上架分别委托 ToolService 处理。 */
@RestController
public class ToolController {
    @Autowired
    private ToolService toolService;

    /**
     * 查询农具目录；读取全部农具并用统一响应格式返回。
     *
     * @return 农具列表
     */
    @GetMapping("/tools")
    public Result<List<Tool>> list() {
        return Result.success(toolService.list());
    }

    @GetMapping("/tools/{id}")
    public Result<Tool> getById(@PathVariable Long id) {
        return Result.success(toolService.getById(id));
    }

    /**
     * 农具上架 API；使用拦截器写入的用户 ID，由 Service 执行管理员校验和保存。
     *
     * @param userId 当前登录用户 ID
     * @param request 农具名称、单位、价格、库存等上架信息
     * @return 新建的农具记录
     */
    @PostMapping("/tools")
    public Result<Tool> create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody ToolRequest request) {
        return Result.success(toolService.create(userId, request));
    }

    /**
     * 管理员更新农具；权限校验和字段映射由 Service 执行。
     *
     * @param userId 当前登录用户 ID
     * @param id 路径中的农具 ID
     * @param request 更新后的农具信息
     * @return 更新后的农具记录
     */
    @PutMapping("/tools/{id}")
    public Result<Tool> update(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ToolRequest request) {
        return Result.success(toolService.update(userId, id, request));
    }

    /**
     * 管理员删除农具；存在租借历史时 Service 会拒绝删除。
     *
     * @param userId 当前登录用户 ID
     * @param id 路径中的农具 ID
     * @return 数据库实际删除的行数
     */
    @DeleteMapping("/tools/{id}")
    public Result<Integer> delete(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(toolService.delete(userId, id));
    }
}
