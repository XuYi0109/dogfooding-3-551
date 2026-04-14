package com.library.dto;

import lombok.Data;

@Data
public class PopularBookDTO {

    private Long bookId;

    private String bookTitle;

    private String isbn;

    private Long borrowCount;

    private Integer rank;
}
