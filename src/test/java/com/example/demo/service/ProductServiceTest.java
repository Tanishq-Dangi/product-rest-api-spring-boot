package com.example.demo.service;

import com.example.demo.domain.Product;
import com.example.demo.dto.PageResponseDto;
import com.example.demo.dto.ProductRequestDto;
import com.example.demo.dto.ProductResponseDto;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ProductService productService;

    private Product product;
    private ProductRequestDto requestDto;
    private ProductResponseDto responseDto;

    @BeforeEach
    void setUp() {
        product = new Product("Test Product", "Description", new BigDecimal("99.99"), 10);
        product.setId(1L);

        requestDto = new ProductRequestDto("Test Product", "Description", new BigDecimal("99.99"), 10);
        responseDto = new ProductResponseDto(1L, "Test Product", "Description", new BigDecimal("99.99"), 10, null, null);
    }

    @Test
    void getAllProducts_ShouldReturnPageResponse() {
        Page<Product> productPage = new PageImpl<>(List.of(product));
        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);
        when(modelMapper.map(product, ProductResponseDto.class)).thenReturn(responseDto);

        PageResponseDto<ProductResponseDto> result = productService.getAllProducts(PageRequest.of(0, 20));

        assertThat(result.content()).hasSize(1);
        assertThat(result.totalElements()).isEqualTo(1);
        verify(productRepository).findAll(any(Pageable.class));
    }

    @Test
    void getProductById_WhenExists_ShouldReturnProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(modelMapper.map(product, ProductResponseDto.class)).thenReturn(responseDto);

        ProductResponseDto result = productService.getProductById(1L);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void getProductById_WhenNotExists_ShouldThrowException() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(1L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Product not found with id: 1");
    }

    @Test
    void createProduct_WhenValid_ShouldSaveAndReturnProduct() {
        when(productRepository.existsByNameIgnoreCase("Test Product")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(modelMapper.map(product, ProductResponseDto.class)).thenReturn(responseDto);

        ProductResponseDto result = productService.createProduct(requestDto);

        assertThat(result).isEqualTo(responseDto);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void createProduct_WhenDuplicateName_ShouldThrowException() {
        when(productRepository.existsByNameIgnoreCase("Test Product")).thenReturn(true);

        assertThatThrownBy(() -> productService.createProduct(requestDto))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessageContaining("already exists");
    }

    @Test
    void updateProduct_WhenExists_ShouldUpdateAndReturnProduct() {
        Product existingProduct = new Product("Old Name", "Old Desc", new BigDecimal("50.00"), 5);
        existingProduct.setId(1L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(productRepository.existsByNameIgnoreCase(requestDto.name())).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(existingProduct);
        when(modelMapper.map(existingProduct, ProductResponseDto.class)).thenReturn(responseDto);

        ProductResponseDto result = productService.updateProduct(1L, requestDto);

        assertThat(result).isEqualTo(responseDto);
        verify(productRepository).save(existingProduct);
    }

    @Test
    void updateProduct_WhenNotExists_ShouldThrowException() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct(1L, requestDto))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteProduct_WhenExists_ShouldDelete() {
        when(productRepository.existsById(1L)).thenReturn(true);

        productService.deleteProduct(1L);

        verify(productRepository).deleteById(1L);
    }

    @Test
    void deleteProduct_WhenNotExists_ShouldThrowException() {
        when(productRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> productService.deleteProduct(1L))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findLowStockProducts_ShouldIncludeStockBelowThreshold() {
        Product lowStockProduct = new Product("Low Stock", "Desc", new BigDecimal("10.00"), 5);
        lowStockProduct.setId(1L);
        ProductResponseDto lowStockDto = new ProductResponseDto(1L, "Low Stock", "Desc", new BigDecimal("10.00"), 5, null, null);

        Page<Product> productPage = new PageImpl<>(List.of(lowStockProduct));
        when(productRepository.findByStockQuantityLessThanEqual(eq(10), any(Pageable.class))).thenReturn(productPage);
        when(modelMapper.map(lowStockProduct, ProductResponseDto.class)).thenReturn(lowStockDto);

        PageResponseDto<ProductResponseDto> result = productService.findLowStockProducts(10, PageRequest.of(0, 20));

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).stockQuantity()).isEqualTo(5);
        verify(productRepository).findByStockQuantityLessThanEqual(eq(10), any(Pageable.class));
    }

    @Test
    void findLowStockProducts_ShouldIncludeStockEqualToThreshold() {
        Product equalStockProduct = new Product("Equal Stock", "Desc", new BigDecimal("10.00"), 10);
        equalStockProduct.setId(1L);
        ProductResponseDto equalStockDto = new ProductResponseDto(1L, "Equal Stock", "Desc", new BigDecimal("10.00"), 10, null, null);

        Page<Product> productPage = new PageImpl<>(List.of(equalStockProduct));
        when(productRepository.findByStockQuantityLessThanEqual(eq(10), any(Pageable.class))).thenReturn(productPage);
        when(modelMapper.map(equalStockProduct, ProductResponseDto.class)).thenReturn(equalStockDto);

        PageResponseDto<ProductResponseDto> result = productService.findLowStockProducts(10, PageRequest.of(0, 20));

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).stockQuantity()).isEqualTo(10);
        verify(productRepository).findByStockQuantityLessThanEqual(eq(10), any(Pageable.class));
    }

    @Test
    void findLowStockProducts_ShouldExcludeStockAboveThreshold() {
        Product highStockProduct = new Product("High Stock", "Desc", new BigDecimal("10.00"), 15);
        highStockProduct.setId(1L);
        ProductResponseDto highStockDto = new ProductResponseDto(1L, "High Stock", "Desc", new BigDecimal("10.00"), 15, null, null);

        Page<Product> productPage = new PageImpl<>(List.of()); // Empty result
        when(productRepository.findByStockQuantityLessThanEqual(eq(10), any(Pageable.class))).thenReturn(productPage);

        PageResponseDto<ProductResponseDto> result = productService.findLowStockProducts(10, PageRequest.of(0, 20));

        assertThat(result.content()).isEmpty();
        verify(productRepository).findByStockQuantityLessThanEqual(eq(10), any(Pageable.class));
    }
}