package com.library.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryDistributionDTO {

    private Long categoryId;
    private String categoryCode;
    private String categoryName;
    private Long bookCount;
    private Long borrowCount;
    private BigDecimal percentage;
}
