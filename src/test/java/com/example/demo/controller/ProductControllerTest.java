package com.example.demo.controller;

import com.example.demo.dto.PageResponseDto;
import com.example.demo.dto.ProductRequestDto;
import com.example.demo.dto.ProductResponseDto;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Test
    void getAllProducts_ShouldReturnProducts() throws Exception {
        ProductResponseDto product = new ProductResponseDto(1L, "Test", "Desc", new BigDecimal("99.99"), 10, null, null);
        PageResponseDto<ProductResponseDto> page = new PageResponseDto<>(
            List.of(product), 0, 20, 1, 1, true, true, false
        );

        when(productService.getAllProducts(any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].name").value("Test"));
    }

    @Test
    void getProductById_WhenExists_ShouldReturnProduct() throws Exception {
        ProductResponseDto product = new ProductResponseDto(1L, "Test", "Desc", new BigDecimal("99.99"), 10, null, null);
        when(productService.getProductById(1L)).thenReturn(product);

        mockMvc.perform(get("/api/v1/products/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("Test"));
    }

    @Test
    void getProductById_WhenNotExists_ShouldReturn404() throws Exception {
        when(productService.getProductById(1L))
            .thenThrow(new ResourceNotFoundException("Product not found with id: 1"));

        mockMvc.perform(get("/api/v1/products/1"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void createProduct_WhenValid_ShouldReturn201() throws Exception {
        ProductRequestDto request = new ProductRequestDto("New Product", "Desc", new BigDecimal("99.99"), 10);
        ProductResponseDto response = new ProductResponseDto(1L, "New Product", "Desc", new BigDecimal("99.99"), 10, null, null);

        when(productService.createProduct(any(ProductRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name": "New Product", "description": "Desc", "price": 99.99, "stockQuantity": 10}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("New Product"));
    }

    @Test
    void createProduct_WhenInvalid_ShouldReturn400() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name": "", "description": "Desc", "price": -1, "stockQuantity": -5}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void updateProduct_WhenValid_ShouldReturnUpdatedProduct() throws Exception {
        ProductResponseDto response = new ProductResponseDto(1L, "Updated", "Desc", new BigDecimal("199.99"), 20, null, null);
        when(productService.updateProduct(eq(1L), any(ProductRequestDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name": "Updated", "description": "Desc", "price": 199.99, "stockQuantity": 20}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    void deleteProduct_WhenExists_ShouldReturn204() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/v1/products/1"))
            .andExpect(status().isNoContent());
    }

    @Test
    void searchProducts_ShouldReturnMatchingProducts() throws Exception {
        ProductResponseDto product = new ProductResponseDto(1L, "Test Product", "Desc", new BigDecimal("99.99"), 10, null, null);
        PageResponseDto<ProductResponseDto> page = new PageResponseDto<>(
            List.of(product), 0, 20, 1, 1, true, true, false
        );

        when(productService.searchProductsByName(eq("Test"), any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/products/search")
                .param("name", "Test"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].name").value("Test Product"));
    }

    @Test
    void findByPriceRange_ShouldReturnProductsInRange() throws Exception {
        ProductResponseDto product = new ProductResponseDto(1L, "Test", "Desc", new BigDecimal("99.99"), 10, null, null);
        PageResponseDto<ProductResponseDto> page = new PageResponseDto<>(
            List.of(product), 0, 20, 1, 1, true, true, false
        );

        when(productService.findByPriceRange(any(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/products/price-range")
                .param("minPrice", "50")
                .param("maxPrice", "150"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].price").value(99.99));
    }

    @Test
    void findLowStockProducts_ShouldIncludeStockBelowThreshold() throws Exception {
        ProductResponseDto product = new ProductResponseDto(1L, "Low Stock", "Desc", new BigDecimal("10.00"), 5, null, null);
        PageResponseDto<ProductResponseDto> page = new PageResponseDto<>(
            List.of(product), 0, 20, 1, 1, true, true, false
        );

        when(productService.findLowStockProducts(eq(10), any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/products/low-stock")
                .param("threshold", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].stockQuantity").value(5));
    }

    @Test
    void findLowStockProducts_ShouldIncludeStockEqualToThreshold() throws Exception {
        ProductResponseDto product = new ProductResponseDto(1L, "Equal Stock", "Desc", new BigDecimal("10.00"), 10, null, null);
        PageResponseDto<ProductResponseDto> page = new PageResponseDto<>(
            List.of(product), 0, 20, 1, 1, true, true, false
        );

        when(productService.findLowStockProducts(eq(10), any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/products/low-stock")
                .param("threshold", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].stockQuantity").value(10));
    }

    @Test
    void findLowStockProducts_ShouldExcludeStockAboveThreshold() throws Exception {
        PageResponseDto<ProductResponseDto> page = new PageResponseDto<>(
            List.of(), 0, 20, 0, 0, true, true, true
        );

        when(productService.findLowStockProducts(eq(10), any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/products/low-stock")
                .param("threshold", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isEmpty());
    }
}