package com.segular.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryTreeDto {
    private Long id;
    private String code;
    private String name;
    private String description;
    private boolean active;
    private List<CategoryTreeDto> children = new ArrayList<>();
    private Long productCount;
}