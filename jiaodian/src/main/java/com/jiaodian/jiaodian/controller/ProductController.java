package com.jiaodian.jiaodian.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.jiaodian.jiaodian.common.Result;
import com.jiaodian.jiaodian.dto.ProductRequest;
import com.jiaodian.jiaodian.entity.Product;
import com.jiaodian.jiaodian.service.ProductService;

/** 农资模块 HTTP 入口；浏览和上架分别委托 ProductService 处理。 */
@RestController
public class ProductController {
    @Autowired
    private ProductService productService;

    /**
     * 农资浏览 API；读取全部产品并包装为统一响应，浏览不要求管理员权限。
     *
     * @return 农资列表
     */
    @GetMapping("/products")
    public Result<List<Product>> list() {
        return Result.success(productService.list());
    }

    /**
     * 按 ID 查询农资详情；不存在时由 Service 返回 404 业务异常。
     *
     * @param id 路径中的农资 ID
     * @return 对应的农资记录
     */
    @GetMapping("/products/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        return Result.success(productService.getById(id));
    }

    /**
     * 农资上架 API；使用拦截器写入的用户 ID，由 Service 执行管理员校验和保存。
     *
     * @param userId 当前登录用户 ID
     * @param request 农资名称、分类、价格、库存等上架信息
     * @return 新建的农资记录
     */
    @PostMapping("/products")
    public Result<Product> create(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody ProductRequest request) {
        return Result.success(productService.create(userId, request));
    }

    @PostMapping(value = "/products/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<String> uploadImage(
            @RequestAttribute("userId") Long userId,
            @RequestPart("file") MultipartFile file) {
        return Result.success(productService.uploadImage(userId, file));
    }

    /**
     * 管理员更新农资；权限校验和字段映射由 Service 执行。
     *
     * @param userId 当前登录用户 ID
     * @param id 路径中的农资 ID
     * @param request 更新后的农资信息
     * @return 更新后的农资记录
     */
    @PutMapping("/products/{id}")
    public Result<Product> update(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        return Result.success(productService.update(userId, id, request));
    }

    /**
     * 管理员删除农资；存在预定或价格历史时 Service 会拒绝删除。
     *
     * @param userId 当前登录用户 ID
     * @param id 路径中的农资 ID
     * @return 数据库实际删除的行数
     */
    @DeleteMapping("/products/{id}")
    public Result<Integer> delete(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(productService.delete(userId, id));
    }
}
