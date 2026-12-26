package com.jiaodian.jiaodian.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.NotificationRequest;
import com.jiaodian.jiaodian.entity.Notification;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.NotificationMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
    @Mock
    private NotificationMapper notificationMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private ImageStorageService imageStorageService;
    @InjectMocks
    private NotificationService notificationService;

    @Test
    void adminCanPublishCategorizedNews() {
        User admin = new User();
        admin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);

        NotificationRequest request = new NotificationRequest();
        request.setTitle("行业资讯");
        request.setContent("行业内容");
        request.setCategory("industry");

        notificationService.create(1L, request);

        ArgumentCaptor<Notification> saved = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper).insert(saved.capture());
        assertEquals("INDUSTRY", saved.getValue().getCategory());
    }

    @Test
    void categoryFilterRejectsUnsupportedCategories() {
        BusinessException error = assertThrows(
                BusinessException.class, () -> notificationService.list("OTHER"));

        assertEquals(400, error.getCode());
        verify(notificationMapper, never()).selectList(any(QueryWrapper.class));
    }

    @Test
    void categoryFilterReturnsAllRecordsMatchingThatCategory() {
        Notification companyNews = new Notification();
        companyNews.setCategory("COMPANY");
        when(notificationMapper.selectList(any(QueryWrapper.class)))
                .thenReturn(List.of(companyNews, companyNews));

        List<Notification> results = notificationService.list(" company ");

        assertEquals(2, results.size());
        ArgumentCaptor<QueryWrapper<Notification>> query =
                ArgumentCaptor.forClass(QueryWrapper.class);
        verify(notificationMapper).selectList(query.capture());
        assertTrue(query.getValue().getSqlSegment().contains("category"));
        assertTrue(query.getValue().getParamNameValuePairs().containsValue("COMPANY"));
    }

    @Test
    void onlyAdminsCanUploadNewsImages() {
        User farmer = new User();
        farmer.setRole("FARMER");
        when(userMapper.selectById(2L)).thenReturn(farmer);

        BusinessException error = assertThrows(
                BusinessException.class, () -> notificationService.uploadImage(2L, null));

        assertEquals(403, error.getCode());
        verifyNoInteractions(imageStorageService);
    }

    @Test
    void adminCanUpdateNewsWithoutChangingItsCreationTime() {
        User admin = new User();
        admin.setRole("ADMIN");
        Notification existing = new Notification();
        existing.setId(8L);
        existing.setTitle("旧标题");
        existing.setCreateTime(new java.util.Date(1234L));
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(notificationMapper.selectById(8L)).thenReturn(existing);

        NotificationRequest request = new NotificationRequest();
        request.setTitle("新标题");
        request.setContent("更新后的内容");
        request.setCategory("INDUSTRY");
        request.setLink("https://example.com");

        Notification updated = notificationService.update(1L, 8L, request);

        assertEquals("新标题", updated.getTitle());
        assertEquals("更新后的内容", updated.getContent());
        assertEquals("INDUSTRY", updated.getCategory());
        assertEquals("https://example.com", updated.getLink());
        assertEquals(new java.util.Date(1234L), updated.getCreateTime());
        verify(notificationMapper).updateById(same(existing));
    }

    @Test
    void adminCanDeleteExistingNews() {
        User admin = new User();
        admin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(notificationMapper.selectById(8L)).thenReturn(new Notification());
        when(notificationMapper.deleteById(8L)).thenReturn(1);

        assertEquals(1, notificationService.delete(1L, 8L));

        verify(notificationMapper).deleteById(8L);
    }

    @Test
    void onlyAdminsCanUpdateOrDeleteNews() {
        User farmer = new User();
        farmer.setRole("FARMER");
        when(userMapper.selectById(2L)).thenReturn(farmer);

        NotificationRequest request = new NotificationRequest();
        assertEquals(403, assertThrows(
                BusinessException.class, () -> notificationService.update(2L, 8L, request))
                .getCode());
        assertEquals(403, assertThrows(
                BusinessException.class, () -> notificationService.delete(2L, 8L))
                .getCode());

        verifyNoInteractions(notificationMapper);
    }
}
