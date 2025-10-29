package com.segular.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateCountryRequest {
    @NotBlank(message = "Le code pays est obligatoire")
    @Size(min = 2, max = 3, message = "Le code pays doit contenir entre 2 et 3 caractères")
    private String code;

    @NotBlank(message = "Le nom du pays est obligatoire")
    @Size(max = 100, message = "Le nom ne peut pas dépasser 100 caractères")
    private String name;

    private Long currencyId;
}