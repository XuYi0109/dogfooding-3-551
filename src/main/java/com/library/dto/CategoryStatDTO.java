package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryStatDTO {

    private Long categoryId;

    private String categoryName;

    private Long borrowCount;

    private Double percentage;
}
