package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponseDto(
    Long id,
    String name,
    String description,
    BigDecimal price,
    Integer stockQuantity,
    Instant createdAt,
    Instant updatedAt
) {}