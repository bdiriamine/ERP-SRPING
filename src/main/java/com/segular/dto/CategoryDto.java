package com.segular.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryDto {
    private Long id;
    private String code;
    private String name;
    private String description;
    private CategoryDto parent;
    private List<CategoryDto> subCategories = new ArrayList<>();
    private boolean active;
    private LocalDateTime createdAt;
    private Long productCount;
}