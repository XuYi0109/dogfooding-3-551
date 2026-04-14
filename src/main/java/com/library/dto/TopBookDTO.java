package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TopBookDTO {

    private Long bookId;

    private String bookTitle;

    private String isbn;

    private String authorName;

    private Long borrowCount;
}
