package com.jiaodian.jiaodian.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jiaodian.jiaodian.common.GlobalExceptionHandler;
import com.jiaodian.jiaodian.service.ProduceCategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ProduceCategoryControllerTest {
    @Mock
    private ProduceCategoryService produceCategoryService;
    @InjectMocks
    private ProduceCategoryController produceCategoryController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(produceCategoryController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void rejectsInvalidCategorySlugBeforeCallingService() throws Exception {
        mockMvc.perform(post("/produce-categories")
                        .requestAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"slug\":\"bad slug\",\"name\":\"辣椒\",\"image\":null,"
                                + "\"description\":\"品类介绍\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("页面标识仅支持小写字母、数字和连字符"));

        verifyNoInteractions(produceCategoryService);
    }
}
