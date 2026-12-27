package com.jiaodian.jiaodian.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.RentalRequest;
import com.jiaodian.jiaodian.dto.ReviewRequest;
import com.jiaodian.jiaodian.entity.Rental;
import com.jiaodian.jiaodian.entity.Tool;
import com.jiaodian.jiaodian.mapper.RentalMapper;
import com.jiaodian.jiaodian.mapper.ToolMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {
    @Mock
    private RentalMapper rentalMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private ToolMapper toolMapper;

    @InjectMocks
    private RentalService rentalService;

    @Test
    void refusesRentalWithEndTimeBeforeStartTime() {
        RentalRequest request = request(new Date(2_000L), new Date(1_000L), 1);

        BusinessException error = assertThrows(BusinessException.class,
                () -> rentalService.create(3L, request));

        assertEquals(400, error.getCode());
        verify(toolMapper, never()).selectByIdForUpdate(9L);
    }

    @Test
    void refusesRentalWhenOverlappingRequestsExceedToolStock() {
        Tool tool = new Tool();
        tool.setId(9L);
        tool.setStock(3);
        when(toolMapper.selectByIdForUpdate(9L)).thenReturn(tool);
        when(rentalMapper.sumReservedQuantity(9L, new Date(1_000L), new Date(3_000L)))
                .thenReturn(2L);

        BusinessException error = assertThrows(BusinessException.class,
                () -> rentalService.create(3L, request(new Date(1_000L), new Date(3_000L), 2)));

        assertEquals(409, error.getCode());
        verify(rentalMapper, never()).insert(any(Rental.class));
    }

    @Test
    void successfulRentalStoresUnitPriceSnapshot() {
        Tool tool = new Tool();
        tool.setId(9L);
        tool.setStock(3);
        tool.setPrice(new BigDecimal("30.00"));
        when(toolMapper.selectByIdForUpdate(9L)).thenReturn(tool);
        when(rentalMapper.sumReservedQuantity(9L, new Date(1_000L), new Date(3_000L)))
                .thenReturn(0L);

        Rental created = rentalService.create(3L, request(new Date(1_000L), new Date(3_000L), 1));

        assertEquals(new BigDecimal("30.00"), created.getUnitPrice());
        ArgumentCaptor<Rental> saved = ArgumentCaptor.forClass(Rental.class);
        verify(rentalMapper).insert(saved.capture());
        assertEquals(new BigDecimal("30.00"), saved.getValue().getUnitPrice());
    }

    @Test
    void rejectedRentalRequiresReasonAndRecordsReviewMetadata() {
        com.jiaodian.jiaodian.entity.User admin = new com.jiaodian.jiaodian.entity.User();
        admin.setRole("ADMIN");
        Rental rental = new Rental();
        rental.setId(5L);
        rental.setStatus("PENDING");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(rentalMapper.selectById(5L)).thenReturn(rental);
        when(rentalMapper.updatePendingStatus(
                eq(5L), eq("REJECTED"), eq(1L), eq("暂不可用"), any(Date.class))).thenReturn(1);

        ReviewRequest request = new ReviewRequest();
        request.setStatus("REJECTED");
        request.setComment("暂不可用");
        Rental reviewed = rentalService.review(1L, 5L, request);

        assertEquals("REJECTED", reviewed.getStatus());
        assertEquals("暂不可用", reviewed.getReviewComment());
        assertEquals(1L, reviewed.getReviewerId());
        org.junit.jupiter.api.Assertions.assertNotNull(reviewed.getReviewTime());
    }

    @Test
    void rentalListsUseJoinedMapperQueries() {
        com.jiaodian.jiaodian.entity.User admin = new com.jiaodian.jiaodian.entity.User();
        admin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(rentalMapper.selectPendingWithNames()).thenReturn(List.of());
        when(rentalMapper.selectMineWithToolName(2L)).thenReturn(List.of());

        rentalService.listPending(1L);
        rentalService.listMine(2L);

        verify(rentalMapper).selectPendingWithNames();
        verify(rentalMapper).selectMineWithToolName(2L);
        verify(rentalMapper, never()).selectList(any());
        verify(userMapper, never()).selectById(2L);
        verify(toolMapper, never()).selectById(any());
    }

    private RentalRequest request(Date startTime, Date endTime, Integer quantity) {
        RentalRequest request = new RentalRequest();
        request.setToolId(9L);
        request.setQuantity(quantity);
        request.setStartTime(startTime);
        request.setEndTime(endTime);
        return request;
    }
}
