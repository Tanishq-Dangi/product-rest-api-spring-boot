package com.example.demo.service;

import com.example.demo.domain.Product;
import com.example.demo.dto.PageResponseDto;
import com.example.demo.dto.ProductRequestDto;
import com.example.demo.dto.ProductResponseDto;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public ProductService(ProductRepository productRepository, ModelMapper modelMapper) {
        this.productRepository = productRepository;
        this.modelMapper = modelMapper;
    }

    public PageResponseDto<ProductResponseDto> getAllProducts(Pageable pageable) {
        Page<Product> productPage = productRepository.findAll(pageable);
        return PageResponseDto.of(productPage.map(this::toResponseDto));
    }

    public ProductResponseDto getProductById(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toResponseDto(product);
    }

    public Optional<ProductResponseDto> getProductByName(String name) {
        return productRepository.findByNameIgnoreCase(name)
            .map(this::toResponseDto);
    }

    @Transactional
    public ProductResponseDto createProduct(ProductRequestDto requestDto) {
        if (productRepository.existsByNameIgnoreCase(requestDto.name())) {
            throw new com.example.demo.exception.DuplicateResourceException(
                "Product with name '" + requestDto.name() + "' already exists");
        }

        Product product = new Product(
            requestDto.name(),
            requestDto.description(),
            requestDto.price(),
            requestDto.stockQuantity()
        );

        Product savedProduct = productRepository.save(product);
        return toResponseDto(savedProduct);
    }

    @Transactional
    public ProductResponseDto updateProduct(Long id, ProductRequestDto requestDto) {
        Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (!existingProduct.getName().equalsIgnoreCase(requestDto.name()) &&
            productRepository.existsByNameIgnoreCase(requestDto.name())) {
            throw new com.example.demo.exception.DuplicateResourceException(
                "Product with name '" + requestDto.name() + "' already exists");
        }

        existingProduct.setName(requestDto.name());
        existingProduct.setDescription(requestDto.description());
        existingProduct.setPrice(requestDto.price());
        existingProduct.setStockQuantity(requestDto.stockQuantity());

        Product updatedProduct = productRepository.save(existingProduct);
        return toResponseDto(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    public PageResponseDto<ProductResponseDto> searchProductsByName(String name, Pageable pageable) {
        Page<Product> productPage = productRepository.findByNameContainingIgnoreCase(name, pageable);
        return PageResponseDto.of(productPage.map(this::toResponseDto));
    }

    public PageResponseDto<ProductResponseDto> findByPriceRange(java.math.BigDecimal minPrice,
                                                                 java.math.BigDecimal maxPrice,
                                                                 Pageable pageable) {
        Page<Product> productPage = productRepository.findByPriceRange(minPrice, maxPrice, pageable);
        return PageResponseDto.of(productPage.map(this::toResponseDto));
    }

    public PageResponseDto<ProductResponseDto> findLowStockProducts(Integer threshold, Pageable pageable) {
        Page<Product> productPage = productRepository.findByStockQuantityLessThanEqual(threshold, pageable);
        return PageResponseDto.of(productPage.map(this::toResponseDto));
    }

    private ProductResponseDto toResponseDto(Product product) {
        return modelMapper.map(product, ProductResponseDto.class);
    }
}