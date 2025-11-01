package com.segular.dto.Country;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CountryDTO {
    private Long id;
    private String name;
    private String code;
    private boolean active;
    private String phoneCode;
    private Long currencyId;
    private String currencyCode;
    private String currencyName;
    private String currencySymbol;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int supplierCount;
    private int clientCount;
    private int warehouseCount;
    private int taxCount;
    private int shippingZoneCount;
}