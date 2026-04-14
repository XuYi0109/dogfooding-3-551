package com.library.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class BorrowTrendDTO {

    private LocalDate date;

    private String period;

    private Long borrowCount;

    private Long returnCount;
}
