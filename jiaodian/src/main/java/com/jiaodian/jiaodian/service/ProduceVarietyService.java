package com.jiaodian.jiaodian.service;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.ProduceVarietyRequest;
import com.jiaodian.jiaodian.entity.ProduceCategory;
import com.jiaodian.jiaodian.entity.ProduceVariety;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.ProduceCategoryMapper;
import com.jiaodian.jiaodian.mapper.ProduceVarietyMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;

/** 农产品品种明细业务；公开读取，新增、编辑和删除仅限管理员。 */
@Service
public class ProduceVarietyService {
    @Autowired
    private ProduceVarietyMapper produceVarietyMapper;
    @Autowired
    private ProduceCategoryMapper produceCategoryMapper;
    @Autowired
    private UserMapper userMapper;

    public List<ProduceVariety> listByCategorySlug(String slug) {
        ProduceCategory category = findCategoryBySlug(slug);
        QueryWrapper<ProduceVariety> query = new QueryWrapper<>();
        query.eq("category_id", category.getId());
        query.orderByAsc("id");
        return produceVarietyMapper.selectList(query);
    }

    public ProduceVariety getById(Long id) {
        ProduceVariety variety = produceVarietyMapper.selectById(id);
        if (variety == null) {
            throw new BusinessException(404, "品种不存在");
        }
        return variety;
    }

    public ProduceVariety create(Long userId, ProduceVarietyRequest request) {
        requireAdmin(userId);
        ensureCategoryExists(request.getCategoryId());

        ProduceVariety variety = new ProduceVariety();
        applyRequest(variety, request);
        produceVarietyMapper.insert(variety);
        return variety;
    }

    public ProduceVariety update(Long userId, Long id, ProduceVarietyRequest request) {
        requireAdmin(userId);
        ProduceVariety variety = produceVarietyMapper.selectById(id);
        if (variety == null) {
            throw new BusinessException(404, "品种不存在");
        }
        ensureCategoryExists(request.getCategoryId());
        applyRequest(variety, request);
        produceVarietyMapper.updateById(variety);
        return variety;
    }

    public int delete(Long userId, Long id) {
        requireAdmin(userId);
        int deleted = produceVarietyMapper.deleteById(id);
        if (deleted == 0) {
            throw new BusinessException(404, "品种不存在");
        }
        return deleted;
    }

    private void applyRequest(ProduceVariety variety, ProduceVarietyRequest request) {
        variety.setCategoryId(request.getCategoryId());
        variety.setName(request.getName().trim());
        variety.setImage(request.getImage() == null || request.getImage().isBlank()
                ? null : request.getImage().trim());
        variety.setDescription(request.getDescription() == null
                ? "" : request.getDescription().trim());
    }

    private ProduceCategory findCategoryBySlug(String slug) {
        QueryWrapper<ProduceCategory> query = new QueryWrapper<>();
        query.eq("slug", slug);
        ProduceCategory category = produceCategoryMapper.selectOne(query);
        if (category == null) {
            throw new BusinessException(404, "产品品类不存在");
        }
        return category;
    }

    private void ensureCategoryExists(Long categoryId) {
        if (categoryId == null || produceCategoryMapper.selectById(categoryId) == null) {
            throw new BusinessException(400, "所属分类不存在");
        }
    }

    private void requireAdmin(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "无权管理产品中心");
        }
    }
}
