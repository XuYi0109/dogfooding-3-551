package com.library.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BorrowTrendDTO {

    private String period;
    private Long borrowCount;
    private Long returnCount;
    private Long overdueCount;
}
