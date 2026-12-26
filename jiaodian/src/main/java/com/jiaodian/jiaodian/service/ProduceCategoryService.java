package com.jiaodian.jiaodian.service;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.ProduceCategoryRequest;
import com.jiaodian.jiaodian.entity.ProduceCategory;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.ProduceCategoryMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;

/** 产品中心品类业务；公开读取，新增、编辑和删除仅限管理员。 */
@Service
public class ProduceCategoryService {
    @Autowired
    private ProduceCategoryMapper produceCategoryMapper;
    @Autowired
    private UserMapper userMapper;

    public List<ProduceCategory> list() {
        QueryWrapper<ProduceCategory> query = new QueryWrapper<>();
        query.orderByAsc("id");
        return produceCategoryMapper.selectList(query);
    }

    public ProduceCategory getBySlug(String slug) {
        QueryWrapper<ProduceCategory> query = new QueryWrapper<>();
        query.eq("slug", slug);
        ProduceCategory category = produceCategoryMapper.selectOne(query);
        if (category == null) {
            throw new BusinessException(404, "产品品类不存在");
        }
        return category;
    }

    public ProduceCategory create(Long userId, ProduceCategoryRequest request) {
        requireAdmin(userId);
        ensureSlugAvailable(request.getSlug(), null);

        ProduceCategory category = new ProduceCategory();
        applyRequest(category, request);
        try {
            produceCategoryMapper.insert(category);
        } catch (DuplicateKeyException exception) {
            throw new BusinessException(409, "页面标识已被使用");
        }
        return category;
    }

    public ProduceCategory update(Long userId, Long id, ProduceCategoryRequest request) {
        requireAdmin(userId);
        ProduceCategory category = produceCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "产品品类不存在");
        }
        ensureSlugAvailable(request.getSlug(), id);
        applyRequest(category, request);
        try {
            produceCategoryMapper.updateById(category);
        } catch (DuplicateKeyException exception) {
            throw new BusinessException(409, "页面标识已被使用");
        }
        return category;
    }

    public int delete(Long userId, Long id) {
        requireAdmin(userId);
        if (produceCategoryMapper.selectById(id) == null) {
            throw new BusinessException(404, "产品品类不存在");
        }
        int deleted = produceCategoryMapper.deleteById(id);
        if (deleted == 0) {
            throw new BusinessException(404, "产品品类不存在");
        }
        return deleted;
    }

    private void applyRequest(ProduceCategory category, ProduceCategoryRequest request) {
        category.setSlug(request.getSlug().trim());
        category.setName(request.getName().trim());
        category.setImage(request.getImage() == null || request.getImage().isBlank()
                ? null : request.getImage().trim());
        category.setDescription(request.getDescription() == null
                ? "" : request.getDescription().trim());
    }

    private void ensureSlugAvailable(String slug, Long excludedId) {
        QueryWrapper<ProduceCategory> query = new QueryWrapper<>();
        query.eq("slug", slug.trim());
        if (excludedId != null) {
            query.ne("id", excludedId);
        }
        if (produceCategoryMapper.selectCount(query) > 0) {
            throw new BusinessException(409, "页面标识已被使用");
        }
    }

    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "无权管理产品中心");
        }
    }
}
