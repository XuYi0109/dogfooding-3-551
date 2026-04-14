package com.library.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BorrowDTO {

    private Long id;

    private Long userId;

    private Long bookId;

    private String bookTitle;

    private String bookIsbn;

    private LocalDateTime borrowDate;

    private LocalDate dueDate;

    private LocalDateTime returnDate;

    private String status;

    private BigDecimal fineAmount;

    private Boolean finePaid;

    private Long overdueDays;
}
