package com.jiaodian.jiaodian.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.GalleryPhotoRequest;
import com.jiaodian.jiaodian.entity.GalleryPhoto;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.GalleryPhotoMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GalleryPhotoServiceTest {
    @Mock
    private GalleryPhotoMapper galleryPhotoMapper;
    @Mock
    private UserMapper userMapper;
    @InjectMocks
    private GalleryPhotoService galleryPhotoService;

    @Test
    void adminCanCreateAndEditGalleryPhoto() {
        User admin = new User();
        admin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);
        GalleryPhotoRequest request = request("田间风光", "/uploads/catalog/field.png");
        request.setDescription("合作社种植基地");

        galleryPhotoService.create(1L, request);
        ArgumentCaptor<GalleryPhoto> created = ArgumentCaptor.forClass(GalleryPhoto.class);
        verify(galleryPhotoMapper).insert(created.capture());
        assertEquals("田间风光", created.getValue().getTitle());
        assertEquals("/uploads/catalog/field.png", created.getValue().getImage());

        GalleryPhoto existing = new GalleryPhoto();
        existing.setId(8L);
        when(galleryPhotoMapper.selectById(8L)).thenReturn(existing);
        request.setTitle("丰收时节");
        request.setImage("https://example.com/harvest.jpg");
        GalleryPhoto updated = galleryPhotoService.update(1L, 8L, request);

        assertEquals("丰收时节", updated.getTitle());
        assertEquals("https://example.com/harvest.jpg", updated.getImage());
        verify(galleryPhotoMapper).updateById(existing);
    }

    @Test
    void adminCanDeletePhotoAndMissingPhotoReturnsNotFound() {
        User admin = new User();
        admin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(galleryPhotoMapper.selectById(8L)).thenReturn(new GalleryPhoto());
        when(galleryPhotoMapper.deleteById(8L)).thenReturn(1);

        assertEquals(1, galleryPhotoService.delete(1L, 8L));
        assertEquals(404, assertThrows(
                BusinessException.class, () -> galleryPhotoService.delete(1L, 99L))
                .getCode());
    }

    @Test
    void nonAdminCannotManageGalleryPhotos() {
        User farmer = new User();
        farmer.setRole("FARMER");
        when(userMapper.selectById(2L)).thenReturn(farmer);

        assertEquals(403, assertThrows(
                BusinessException.class,
                () -> galleryPhotoService.create(2L, request("图集", "/photo.jpg")))
                .getCode());
        assertEquals(403, assertThrows(
                BusinessException.class,
                () -> galleryPhotoService.update(2L, 8L, request("图集", "/photo.jpg")))
                .getCode());
        assertEquals(403, assertThrows(
                BusinessException.class, () -> galleryPhotoService.delete(2L, 8L))
                .getCode());

        verifyNoInteractions(galleryPhotoMapper);
    }

    @Test
    void missingPhotoCannotBeUpdated() {
        User admin = new User();
        admin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);

        assertEquals(404, assertThrows(
                BusinessException.class,
                () -> galleryPhotoService.update(1L, 99L, request("图集", "/photo.jpg")))
                .getCode());
        verify(galleryPhotoMapper, never()).updateById(org.mockito.ArgumentMatchers.any(GalleryPhoto.class));
    }

    private GalleryPhotoRequest request(String title, String image) {
        GalleryPhotoRequest request = new GalleryPhotoRequest();
        request.setTitle(title);
        request.setImage(image);
        return request;
    }
}
