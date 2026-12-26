package com.jiaodian.jiaodian.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.ArgumentCaptor;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.dto.ProfileRequest;
import com.jiaodian.jiaodian.dto.RegisterRequest;
import com.jiaodian.jiaodian.entity.User;
import com.jiaodian.jiaodian.mapper.UserMapper;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    @Test
    void userManagementMethodsRequireAdmin() {
        User farmer = new User();
        farmer.setRole("FARMER");
        when(userMapper.selectById(1L)).thenReturn(farmer);

        assertEquals(403, assertThrows(
                BusinessException.class, () -> userService.list(1L)).getCode());
        assertEquals(403, assertThrows(
                BusinessException.class, () -> userService.getById(1L, 2L)).getCode());
        assertEquals(403, assertThrows(
                BusinessException.class, () -> userService.delete(1L, 2L)).getCode());
        assertEquals(403, assertThrows(
                BusinessException.class, () -> userService.update(1L, 2L, new ProfileRequest())).getCode());
    }

    @Test
    void updateRequiresAdminAndPreservesIdentityFields() {
        User admin = new User();
        admin.setId(1L);
        admin.setRole("ADMIN");
        User existing = new User();
        existing.setId(2L);
        existing.setUsername("existing-user");
        existing.setPassword("existing-hash");
        existing.setRole("FARMER");
        existing.setName("Old name");
        existing.setPhone("Old phone");
        existing.setAddress("Old address");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(userMapper.selectById(2L)).thenReturn(existing);

        ProfileRequest request = new ProfileRequest();
        request.setName("New name");
        request.setPhone("New phone");
        request.setAddress("New address");

        User updated = userService.update(1L, 2L, request);

        assertSame(existing, updated);
        assertEquals("existing-user", updated.getUsername());
        assertEquals("existing-hash", updated.getPassword());
        assertEquals("FARMER", updated.getRole());
        assertEquals("New name", updated.getName());
        assertEquals("New phone", updated.getPhone());
        assertEquals("New address", updated.getAddress());
    }

    @Test
    void adminUpdateLeavesOmittedProfileFieldsUnchanged() {
        User admin = new User();
        admin.setRole("ADMIN");
        User existing = new User();
        existing.setName("Existing name");
        existing.setPhone("Existing phone");
        existing.setAddress("Existing address");
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(userMapper.selectById(2L)).thenReturn(existing);

        ProfileRequest request = new ProfileRequest();
        request.setPhone("New phone");

        userService.update(1L, 2L, request);

        assertEquals("Existing name", existing.getName());
        assertEquals("New phone", existing.getPhone());
        assertEquals("Existing address", existing.getAddress());
    }

    @Test
    void publicRegistrationAlwaysCreatesFarmerAndHashesPassword() {
        when(userMapper.selectCount(any(QueryWrapper.class))).thenReturn(0L);
        RegisterRequest request = new RegisterRequest();
        request.setUsername("  new-farmer  ");
        request.setPassword("safe-pass-123");

        userService.register(request);

        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(savedUser.capture());
        assertEquals("new-farmer", savedUser.getValue().getUsername());
        assertEquals("FARMER", savedUser.getValue().getRole());
        assertTrue(
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                        .matches("safe-pass-123", savedUser.getValue().getPassword()));
    }

    @Test
    void registrationRejectsBcryptPasswordsOverTheUtf8ByteLimit() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("farmer");
        request.setPassword("农".repeat(25));

        BusinessException error = assertThrows(
                BusinessException.class, () -> userService.register(request));

        assertEquals(400, error.getCode());
    }
}
