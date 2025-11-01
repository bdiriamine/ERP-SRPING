package com.segular.dto.ShippingZone;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShippingZoneDTO {
    private Long id;
    private String name;
    private String code;
    private BigDecimal baseRate;
    private Set<Long> countryIds;
    private Set<String> countryNames;
    private Set<Long> shippingMethodIds;
    private Set<String> shippingMethodNames;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}