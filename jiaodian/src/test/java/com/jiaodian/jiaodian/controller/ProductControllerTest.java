package com.jiaodian.jiaodian.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.jiaodian.jiaodian.common.BusinessException;
import com.jiaodian.jiaodian.common.GlobalExceptionHandler;
import com.jiaodian.jiaodian.entity.Product;
import com.jiaodian.jiaodian.service.ProductService;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {
    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(productController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void returnsProductById() throws Exception {
        Product product = new Product();
        product.setId(7L);
        product.setName("尿素");
        when(productService.getById(7L)).thenReturn(product);

        mockMvc.perform(get("/products/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(7))
                .andExpect(jsonPath("$.data.name").value("尿素"));
    }

    @Test
    void returnsNotFoundWhenProductDoesNotExist() throws Exception {
        when(productService.getById(99L)).thenThrow(new BusinessException(404, "农资不存在"));

        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("农资不存在"));
    }

    @Test
    void rejectsPriceOutsideDatabaseRangeBeforeInserting() throws Exception {
        mockMvc.perform(post("/products")
                        .requestAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"肥料\",\"category\":\"肥料\",\"unit\":\"袋\","
                                + "\"price\":100000000,\"stock\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("农资价格最多支持 8 位整数和 2 位小数"));

        verifyNoInteractions(productService);
    }

    @Test
    void uploadsProductImageThroughCatalogEndpoint() throws Exception {
        MockMultipartFile image = new MockMultipartFile(
                "file", "product.png", "image/png", new byte[] {1});
        when(productService.uploadImage(1L, image)).thenReturn("/api/uploads/catalog/image.png");

        mockMvc.perform(multipart("/products/images")
                        .file(image)
                        .requestAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("/api/uploads/catalog/image.png"));
    }
}
