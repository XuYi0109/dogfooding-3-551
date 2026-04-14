package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BorrowTrendDTO {

    private LocalDate date;

    private Long borrowCount;

    private Long returnCount;
}
