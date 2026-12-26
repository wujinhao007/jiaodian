package com.jiaodian.jiaodian.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.ProductRequest;
import com.jiaodian.jiaodian.entity.Product;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.PriceRecordMapper;
import com.jiaodian.jiaodian.mapper.ProductMapper;
import com.jiaodian.jiaodian.mapper.ReservationMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductMapper productMapper;
    @Mock
    private ReservationMapper reservationMapper;
    @Mock
    private PriceRecordMapper priceRecordMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private ImageStorageService imageStorageService;

    @InjectMocks
    private ProductService productService;

    @Test
    void adminCanUploadCatalogImage() {
        User admin = new User();
        admin.setRole("ADMIN");
        MockMultipartFile image = new MockMultipartFile(
                "file", "product.png", "image/png", new byte[] {1});
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(imageStorageService.storeCatalogImage(image)).thenReturn("/api/uploads/catalog/image.png");

        String imageUrl = productService.uploadImage(1L, image);

        assertEquals("/api/uploads/catalog/image.png", imageUrl);
        verify(imageStorageService).storeCatalogImage(image);
    }

    @Test
    void farmerCannotUploadCatalogImage() {
        User farmer = new User();
        farmer.setRole("FARMER");
        when(userMapper.selectById(2L)).thenReturn(farmer);

        BusinessException error = assertThrows(
                BusinessException.class, () -> productService.uploadImage(2L, null));

        assertEquals(403, error.getCode());
        verify(imageStorageService, never()).storeCatalogImage(any());
    }

    @Test
    void updateChangesProductFieldsOnExistingRecord() {
        User admin = new User();
        admin.setRole("ADMIN");
        Product existing = new Product();
        existing.setId(8L);
        existing.setStock(6);
        Product saved = new Product();
        saved.setId(8L);
        saved.setName("复合肥");
        saved.setCategory("化肥");
        saved.setStock(6);
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(productMapper.selectById(8L)).thenReturn(existing, saved);

        ProductRequest request = new ProductRequest();
        request.setName("复合肥");
        request.setCategory("化肥");
        request.setUnit("袋");
        request.setPrice(new BigDecimal("128.00"));
        request.setStock(20);
        request.setDescription("春季用肥");

        Product updated = productService.update(1L, 8L, request);

        assertSame(saved, updated);
        assertEquals(8L, updated.getId());
        assertEquals("复合肥", updated.getName());
        assertEquals("化肥", updated.getCategory());
        assertEquals(6, updated.getStock());
        verify(productMapper).updateDetails(
                8L,
                "复合肥",
                "化肥",
                "袋",
                new BigDecimal("128.00"),
                "春季用肥",
                null);
        verify(productMapper, never()).updateById(existing);
    }

    @Test
    void refusesDeletingProductWithReservations() {
        User admin = new User();
        admin.setRole("ADMIN");
        Product product = new Product();
        product.setId(8L);
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(productMapper.selectById(8L)).thenReturn(product);
        when(reservationMapper.selectCount(any())).thenReturn(1L);

        BusinessException error = assertThrows(
                BusinessException.class, () -> productService.delete(1L, 8L));

        assertEquals(409, error.getCode());
        verify(productMapper, never()).deleteById(8L);
    }

    @Test
    void refusesDeletingProductWithPriceHistory() {
        User admin = new User();
        admin.setRole("ADMIN");
        Product product = new Product();
        product.setId(8L);
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(productMapper.selectById(8L)).thenReturn(product);
        when(reservationMapper.selectCount(any())).thenReturn(0L);
        when(priceRecordMapper.countByProductId(8L)).thenReturn(1L);

        BusinessException error = assertThrows(
                BusinessException.class, () -> productService.delete(1L, 8L));

        assertEquals(409, error.getCode());
        verify(productMapper, never()).deleteById(8L);
    }
}
