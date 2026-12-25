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

    @InjectMocks
    private ProductService productService;

    @Test
    void updateChangesProductFieldsOnExistingRecord() {
        User admin = new User();
        admin.setRole("ADMIN");
        Product existing = new Product();
        existing.setId(8L);
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(productMapper.selectById(8L)).thenReturn(existing);

        ProductRequest request = new ProductRequest();
        request.setName("复合肥");
        request.setCategory("化肥");
        request.setUnit("袋");
        request.setPrice(new BigDecimal("128.00"));
        request.setStock(20);
        request.setDescription("春季用肥");

        Product updated = productService.update(1L, 8L, request);

        assertSame(existing, updated);
        assertEquals(8L, updated.getId());
        assertEquals("复合肥", updated.getName());
        assertEquals("化肥", updated.getCategory());
        assertEquals(20, updated.getStock());
        verify(productMapper).updateById(existing);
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
