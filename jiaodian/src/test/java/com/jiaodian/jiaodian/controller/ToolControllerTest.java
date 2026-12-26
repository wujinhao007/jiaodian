package com.jiaodian.jiaodian.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.jiaodian.jiaodian.common.GlobalExceptionHandler;
import com.jiaodian.jiaodian.entity.Tool;
import com.jiaodian.jiaodian.service.ToolService;

@ExtendWith(MockitoExtension.class)
class ToolControllerTest {
    @Mock
    private ToolService toolService;

    @InjectMocks
    private ToolController toolController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(toolController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void returnsToolDetailsIncludingImage() throws Exception {
        Tool tool = new Tool();
        tool.setId(12L);
        tool.setName("播种机");
        tool.setImage("/api/uploads/catalog/seeder.png");
        when(toolService.getById(12L)).thenReturn(tool);

        mockMvc.perform(get("/tools/12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(12))
                .andExpect(jsonPath("$.data.name").value("播种机"))
                .andExpect(jsonPath("$.data.image").value("/api/uploads/catalog/seeder.png"));
    }
}
