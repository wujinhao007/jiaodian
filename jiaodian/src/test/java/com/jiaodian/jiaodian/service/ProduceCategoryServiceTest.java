package com.jiaodian.jiaodian.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.ProduceCategoryRequest;
import com.jiaodian.jiaodian.entity.ProduceCategory;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.ProduceCategoryMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

@ExtendWith(MockitoExtension.class)
class ProduceCategoryServiceTest {
    @Mock
    private ProduceCategoryMapper produceCategoryMapper;
    @Mock
    private UserMapper userMapper;
    @InjectMocks
    private ProduceCategoryService produceCategoryService;

    @Test
    void adminCanCreateCategoryWithImageAndDescription() {
        User admin = new User();
        admin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);

        ProduceCategoryRequest request = request("xiaomi-la", "小米辣");
        request.setImage("/uploads/catalog/pepper.png");
        request.setDescription("合作社种植品类");

        ProduceCategory created = produceCategoryService.create(1L, request);

        ArgumentCaptor<ProduceCategory> saved = ArgumentCaptor.forClass(ProduceCategory.class);
        verify(produceCategoryMapper).insert(saved.capture());
        assertEquals("小米辣", created.getName());
        assertEquals("/uploads/catalog/pepper.png", saved.getValue().getImage());
        assertEquals("合作社种植品类", saved.getValue().getDescription());
    }

    @Test
    void databaseDuplicateSlugRaceBecomesConflictResponse() {
        User admin = new User();
        admin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);
        doThrow(new DuplicateKeyException("duplicate slug"))
                .when(produceCategoryMapper).insert(any(ProduceCategory.class));

        BusinessException error = assertThrows(
                BusinessException.class,
                () -> produceCategoryService.create(1L, request("racing-slug", "竞争品类")));

        assertEquals(409, error.getCode());
    }

    @Test
    void adminCanEditCategoryAndChangeItsSlug() {
        User admin = new User();
        admin.setRole("ADMIN");
        ProduceCategory existing = new ProduceCategory();
        existing.setId(8L);
        existing.setSlug("old-name");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(produceCategoryMapper.selectById(8L)).thenReturn(existing);

        ProduceCategory updated = produceCategoryService.update(1L, 8L, request("new-name", "新名称"));

        assertEquals("new-name", updated.getSlug());
        assertEquals("新名称", updated.getName());
        verify(produceCategoryMapper).updateById(existing);
    }

    @Test
    void rejectsDuplicateSlugAndNonAdminWrites() {
        User admin = new User();
        admin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(produceCategoryMapper.selectCount(any(QueryWrapper.class))).thenReturn(1L);

        BusinessException duplicate = assertThrows(
                BusinessException.class,
                () -> produceCategoryService.create(1L, request("same-slug", "重复")));
        assertEquals(409, duplicate.getCode());

        User farmer = new User();
        farmer.setRole("FARMER");
        when(userMapper.selectById(2L)).thenReturn(farmer);
        BusinessException forbidden = assertThrows(
                BusinessException.class,
                () -> produceCategoryService.create(2L, request("farmer-item", "无权限")));
        assertEquals(403, forbidden.getCode());
        verify(produceCategoryMapper, never()).insert(any(ProduceCategory.class));
    }

    @Test
    void missingCategoryCannotBeUpdatedOrDeleted() {
        User admin = new User();
        admin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);

        assertEquals(404, assertThrows(
                BusinessException.class,
                () -> produceCategoryService.update(1L, 88L, request("new-name", "品类")))
                .getCode());
        assertEquals(404, assertThrows(
                BusinessException.class, () -> produceCategoryService.delete(1L, 88L))
                .getCode());
        verify(produceCategoryMapper, never()).updateById(any(ProduceCategory.class));
        verify(produceCategoryMapper, never()).deleteById(88L);
    }

    private ProduceCategoryRequest request(String slug, String name) {
        ProduceCategoryRequest request = new ProduceCategoryRequest();
        request.setSlug(slug);
        request.setName(name);
        return request;
    }
}
