package com.segular.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public  class CountryInfoDTO {
    private Long id;
    private String name;
    private String code;
    private boolean active;
    private String phoneCode;
}