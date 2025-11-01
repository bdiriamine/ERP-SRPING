package com.segular.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientDTO {
    private Long id;
    private String code;
    private String name;
    private String contactEmail;
    private String contactPhone;
    private String contactPerson;
    private String address;
    private Long countryId;
    private String countryName;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}