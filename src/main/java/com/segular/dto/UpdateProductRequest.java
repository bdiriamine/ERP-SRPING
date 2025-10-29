package com.segular.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateProductRequest {
    @Size(max = 255, message = "Le nom ne peut pas dépasser 255 caractères")
    private String name;

    private String description;
    private Long categoryId;
    private Long unitId;
    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private BigDecimal currentStock;
    private BigDecimal minStock;
    private BigDecimal maxStock;
    private Boolean active;
}
