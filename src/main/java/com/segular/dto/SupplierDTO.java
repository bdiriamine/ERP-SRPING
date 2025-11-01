package com.segular.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierDTO {
    private Long id;
    private String code;
    private String name;
    private String contactEmail;
    private String contactPhone;
    private String contactPerson;
    private String address;
    private Long countryId;
    private String countryName;
    private String website;
    private String matriculeFiscal;
    private boolean active;
    private Set<Long> productIds;
    private Set<Long> orderIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}