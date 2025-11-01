package com.segular.dto.Tax;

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
public class TaxDTO {
    private Long id;
    private String code;
    private String name;
    private String description;
    private BigDecimal taxRate;
    private Boolean isDefault;
    private Boolean isCompound;
    private String type; // Using String instead of enum for flexibility
    private Boolean active;
    private Long countryId;
    private String countryName;
    private Set<Long> productIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Business logic methods
    public BigDecimal getRateAsDecimal() {
        return taxRate != null ?
                taxRate.divide(BigDecimal.valueOf(100), 4, BigDecimal.ROUND_HALF_UP) :
                BigDecimal.ZERO;
    }

    public BigDecimal calculateTaxAmount(BigDecimal amount) {
        if (amount == null || taxRate == null) {
            return BigDecimal.ZERO;
        }
        return amount.multiply(getRateAsDecimal())
                .setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public BigDecimal calculateAmountWithTax(BigDecimal amountWithoutTax) {
        if (amountWithoutTax == null) {
            return null;
        }
        return amountWithoutTax.add(calculateTaxAmount(amountWithoutTax));
    }
}