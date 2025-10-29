package com.segular.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ProductDto {
    private Long id;
    private String code;
    private String name;
    private String description;
    private CategoryDto category;
    private UnitDto unit;
    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private BigDecimal currentStock;
    private BigDecimal minStock;
    private BigDecimal maxStock;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Champs calculés
    private BigDecimal profitMargin;
    private BigDecimal profitPercentage;
    private boolean lowStock;
    private boolean overstock;
}
