package com.library.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ReturnResponseDTO {

    private Long borrowId;

    private LocalDateTime returnDate;

    private Long overdueDays;

    private BigDecimal fineAmount;

    private String message;
}
