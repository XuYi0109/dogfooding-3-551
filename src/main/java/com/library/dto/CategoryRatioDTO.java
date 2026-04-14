package com.library.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CategoryRatioDTO {

    private Long categoryId;

    private String categoryName;

    private Long borrowCount;

    private BigDecimal ratio;
}
