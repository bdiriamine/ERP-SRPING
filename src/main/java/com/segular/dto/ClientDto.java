package com.segular.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientDto {
    private Long id;
    private String code;
    private String name;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private CountryDto country;
    private boolean active;
    private LocalDateTime createdAt;
}
