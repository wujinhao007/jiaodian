package com.jiaodian.jiaodian.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.AdminManagementMapper;
import com.jiaodian.jiaodian.mapper.UserMapper;
import com.jiaodian.jiaodian.vo.FarmerTransactionVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminManagementServiceTest {
    @Mock
    private UserMapper userMapper;
    @Mock
    private AdminManagementMapper adminManagementMapper;
    @InjectMocks
    private AdminManagementService service;

    @Test
    void farmerActivityRequiresAdminBeforeReadingTransactions() {
        User farmer = new User();
        farmer.setRole("FARMER");
        when(userMapper.selectById(1L)).thenReturn(farmer);

        BusinessException error = assertThrows(
                BusinessException.class, () -> service.getFarmerActivity(1L, 2L));

        assertEquals(403, error.getCode());
        verifyNoInteractions(adminManagementMapper);
    }

    @Test
    void farmerActivityReturnsFarmerAndAllRelatedTransactions() {
        User admin = new User();
        admin.setRole("ADMIN");
        User farmer = new User();
        farmer.setId(2L);
        farmer.setRole("FARMER");
        FarmerTransactionVO transaction = new FarmerTransactionVO();
        transaction.setItemName("种子");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(userMapper.selectById(2L)).thenReturn(farmer);
        when(adminManagementMapper.selectTransactionsByFarmer(2L))
                .thenReturn(List.of(transaction));

        var activity = service.getFarmerActivity(1L, 2L);

        assertSame(farmer, activity.getFarmer());
        assertEquals(List.of(transaction), activity.getTransactions());
        verify(adminManagementMapper).selectTransactionsByFarmer(2L);
    }

    @Test
    void nonFarmerTargetIsNotReturnedAsFarmerActivity() {
        User admin = new User();
        admin.setRole("ADMIN");
        User anotherAdmin = new User();
        anotherAdmin.setRole("ADMIN");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(userMapper.selectById(2L)).thenReturn(anotherAdmin);

        BusinessException error = assertThrows(
                BusinessException.class, () -> service.getFarmerActivity(1L, 2L));

        assertEquals(404, error.getCode());
        verify(adminManagementMapper, never()).selectTransactionsByFarmer(any());
    }

    @Test
    void farmerDirectoryRequiresAdmin() {
        User farmer = new User();
        farmer.setRole("FARMER");
        when(userMapper.selectById(1L)).thenReturn(farmer);

        assertEquals(403, assertThrows(
                BusinessException.class, () -> service.listFarmers(1L)).getCode());
        verify(userMapper, never()).selectList(ArgumentMatchers.<QueryWrapper<User>>any());
    }
}
