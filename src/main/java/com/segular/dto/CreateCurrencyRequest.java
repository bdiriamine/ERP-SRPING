package com.segular.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateCurrencyRequest {
    @NotBlank(message = "Le code devise est obligatoire")
    @Size(min = 3, max = 3, message = "Le code devise doit contenir exactement 3 caractères")
    private String code;

    @NotBlank(message = "Le nom de la devise est obligatoire")
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères")
    private String name;

    @Size(max = 10, message = "Le symbole ne peut pas dépasser 10 caractères")
    private String symbol;

    private BigDecimal exchangeRate;
    private Boolean isBaseCurrency;
}