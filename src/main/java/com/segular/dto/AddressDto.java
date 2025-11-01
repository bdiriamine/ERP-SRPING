package com.segular.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Address Data Transfer Object")
public class AddressDto {
    @Schema(description = "Unique identifier of the address", example = "1")
    private Long id;

    @NotBlank(message = "La rue est obligatoire")
    @Size(max = 255, message = "La rue ne peut pas dépasser 255 caractères")
    @Schema(description = "Street address", example = "123 Rue de la Paix")
    private String street;

    @NotBlank(message = "La ville est obligatoire")
    @Size(max = 100, message = "La ville ne peut pas dépasser 100 caractères")
    @Schema(description = "City", example = "Paris")
    private String city;

    @NotBlank(message = "Le code postal est obligatoire")
    @Size(max = 20, message = "Le code postal ne peut pas dépasser 20 caractères")
    @Schema(description = "Postal code", example = "75001")
    private String postalCode;

    @NotBlank(message = "Le pays est obligatoire")
    @Size(max = 100, message = "Le pays ne peut pas dépasser 100 caractères")
    @Schema(description = "Country", example = "France")
    private String country;

    @Schema(description = "State/Province", example = "Île-de-France")
    private String state;

    @Schema(description = "Whether this is the primary address", example = "true")
    private boolean primary;

    @Schema(description = "Whether this is the shipping address", example = "true")
    private boolean shippingAddress;

    @Schema(description = "Whether this is the billing address", example = "true")
    private boolean billingAddress;

    @Schema(description = "Address type", example = "HOME", allowableValues = {"HOME", "WORK", "OTHER"})
    private String addressType;

    @Schema(description = "Address label", example = "Maison")
    private String label;

    @Schema(description = "User ID who owns this address")
    private Long userId;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WarehouseDTO {
        private Long id;
        private String name;
        private String code;
        private AddressDto address;
        private Long countryId;
        private String countryName;
        private Set<Long> stockIds;
        private Set<Long> orderIds;
        private boolean active;
        private LocalDateTime createdAt;
    }
}