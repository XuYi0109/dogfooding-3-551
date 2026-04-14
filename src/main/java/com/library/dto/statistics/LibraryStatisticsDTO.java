package com.library.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LibraryStatisticsDTO {

    private Long totalBooks;
    private Long totalBorrowRecords;
    private Long activeBorrowings;
    private Long overdueBorrowings;
    private Long totalUsers;
    private BigDecimal totalOverdueFees;
    private Double averageBorrowDuration;
}
