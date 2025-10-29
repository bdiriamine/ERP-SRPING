package com.segular.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CountryResponseDto {
    private Long id;
    private String code;
    private String name;
    private String currencyCode;
    private String currencyName;
    private String currencySymbol;
    private boolean active;
}