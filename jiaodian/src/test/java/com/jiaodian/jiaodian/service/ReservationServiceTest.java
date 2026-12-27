package com.jiaodian.jiaodian.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.ReservationRequest;
import com.jiaodian.jiaodian.dto.ReviewRequest;
import com.jiaodian.jiaodian.entity.Product;
import com.jiaodian.jiaodian.entity.Reservation;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.ProductMapper;
import com.jiaodian.jiaodian.mapper.ReservationMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
    @Mock
    private ReservationMapper reservationMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void refusesReservationWhenStockIsInsufficient() {
        when(productMapper.reserveStock(8L, 4)).thenReturn(0);
        when(productMapper.selectById(8L)).thenReturn(new Product());

        BusinessException error = assertThrows(BusinessException.class,
                () -> reservationService.create(3L, request(8L, 4)));

        assertEquals(409, error.getCode());
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    void successfulReservationStoresUnitPriceSnapshot() {
        Product product = new Product();
        product.setId(8L);
        product.setPrice(new BigDecimal("15.00"));
        when(productMapper.selectById(8L)).thenReturn(product);
        when(productMapper.reserveStock(8L, 3)).thenReturn(1);

        Reservation created = reservationService.create(3L, request(8L, 3));

        assertEquals(new BigDecimal("15.00"), created.getUnitPrice());
        ArgumentCaptor<Reservation> saved = ArgumentCaptor.forClass(Reservation.class);
        verify(reservationMapper).insert(saved.capture());
        assertEquals(new BigDecimal("15.00"), saved.getValue().getUnitPrice());
    }

    @Test
    void rejectedReservationRestoresReservedStockOnlyOnce() {
        User admin = new User();
        admin.setRole("ADMIN");
        Reservation reservation = new Reservation();
        reservation.setId(5L);
        reservation.setProductId(8L);
        reservation.setQuantity(2);
        reservation.setStatus("PENDING");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(reservationMapper.selectById(5L)).thenReturn(reservation);
        when(reservationMapper.updatePendingStatus(
                eq(5L), eq("REJECTED"), eq(1L), eq("库存不足"), any(java.util.Date.class))).thenReturn(1);
        when(productMapper.restoreStock(8L, 2)).thenReturn(1);

        ReviewRequest request = new ReviewRequest();
        request.setStatus("REJECTED");
        request.setComment("库存不足");
        Reservation reviewed = reservationService.review(1L, 5L, request);

        assertEquals("REJECTED", reviewed.getStatus());
        assertEquals("库存不足", reviewed.getReviewComment());
        assertEquals(1L, reviewed.getReviewerId());
        verify(productMapper).restoreStock(8L, 2);
    }

    @Test
    void doesNotRestoreStockWhenReservationWasAlreadyReviewed() {
        User admin = new User();
        admin.setRole("ADMIN");
        Reservation reservation = new Reservation();
        reservation.setId(5L);
        reservation.setStatus("REJECTED");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(reservationMapper.selectById(5L)).thenReturn(reservation);

        ReviewRequest request = new ReviewRequest();
        request.setStatus("REJECTED");
        BusinessException error = assertThrows(BusinessException.class,
                () -> reservationService.review(1L, 5L, request));

        assertEquals(409, error.getCode());
        verify(productMapper, never()).restoreStock(8L, 2);
    }

    @Test
    void rejectedReservationRequiresAReason() {
        User admin = new User();
        admin.setRole("ADMIN");
        Reservation reservation = new Reservation();
        reservation.setId(5L);
        reservation.setStatus("PENDING");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(reservationMapper.selectById(5L)).thenReturn(reservation);

        ReviewRequest request = new ReviewRequest();
        request.setStatus("REJECTED");
        BusinessException error = assertThrows(
                BusinessException.class, () -> reservationService.review(1L, 5L, request));

        assertEquals(400, error.getCode());
        verify(reservationMapper, never()).updatePendingStatus(
                any(), any(), any(), any(), any());
    }

    @Test
    void reservationListsUseJoinedMapperQueries() {
        User admin = new User();
        admin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(reservationMapper.selectPendingWithNames()).thenReturn(List.of());
        when(reservationMapper.selectMineWithProductName(2L)).thenReturn(List.of());

        reservationService.listPending(1L);
        reservationService.listMine(2L);

        verify(reservationMapper).selectPendingWithNames();
        verify(reservationMapper).selectMineWithProductName(2L);
        verify(reservationMapper, never()).selectList(any());
        verify(userMapper, never()).selectById(2L);
        verify(productMapper, never()).selectById(any());
    }

    private ReservationRequest request(Long productId, Integer quantity) {
        ReservationRequest request = new ReservationRequest();
        request.setProductId(productId);
        request.setQuantity(quantity);
        return request;
    }
}
