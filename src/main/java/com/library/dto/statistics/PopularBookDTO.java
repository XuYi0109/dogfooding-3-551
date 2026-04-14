package com.library.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PopularBookDTO {

    private Long bookId;
    private String bookTitle;
    private String bookIsbn;
    private String authorName;
    private String categoryName;
    private Long borrowCount;
}
