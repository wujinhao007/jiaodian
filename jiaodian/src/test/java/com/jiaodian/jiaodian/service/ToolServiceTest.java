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
import com.jiaodian.jiaodian.dto.ToolRequest;
import com.jiaodian.jiaodian.entity.Tool;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.RentalMapper;
import com.jiaodian.jiaodian.mapper.ToolMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;

@ExtendWith(MockitoExtension.class)
class ToolServiceTest {
    @Mock
    private ToolMapper toolMapper;
    @Mock
    private RentalMapper rentalMapper;
    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ToolService toolService;

    @Test
    void updateChangesToolFieldsOnExistingRecord() {
        User admin = new User();
        admin.setRole("ADMIN");
        Tool existing = new Tool();
        existing.setId(9L);
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(toolMapper.selectById(9L)).thenReturn(existing);

        ToolRequest request = new ToolRequest();
        request.setName("拖拉机");
        request.setUnit("台");
        request.setPrice(new BigDecimal("200.00"));
        request.setStock(3);
        request.setDescription("大型耕地拖拉机");

        Tool updated = toolService.update(1L, 9L, request);

        assertSame(existing, updated);
        assertEquals(9L, updated.getId());
        assertEquals("拖拉机", updated.getName());
        assertEquals(3, updated.getStock());
        verify(toolMapper).updateById(existing);
    }

    @Test
    void refusesDeletingToolWithRentalHistory() {
        User admin = new User();
        admin.setRole("ADMIN");
        Tool tool = new Tool();
        tool.setId(9L);
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(toolMapper.selectById(9L)).thenReturn(tool);
        when(rentalMapper.selectCount(any())).thenReturn(1L);

        BusinessException error = assertThrows(
                BusinessException.class, () -> toolService.delete(1L, 9L));

        assertEquals(409, error.getCode());
        verify(toolMapper, never()).deleteById(9L);
    }
}
