package com.segular.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateCurrencyRequest {
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères")
    private String name;

    @Size(max = 10, message = "Le symbole ne peut pas dépasser 10 caractères")
    private String symbol;

    private BigDecimal exchangeRate;
    private Boolean isBaseCurrency;
    private Boolean active;
}