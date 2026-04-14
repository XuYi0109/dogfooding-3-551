package com.library.mapper;

import com.library.dto.BookDTO;
import com.library.entity.Book;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BookMapper {

    public BookDTO toDTO(Book book) {
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setIsbn(book.getIsbn());
        dto.setDescription(book.getDescription());
        dto.setPublicationDate(book.getPublicationDate());
        dto.setPrice(book.getPrice());
        dto.setTotalCopies(book.getTotalCopies());
        dto.setAvailableCopies(book.getAvailableCopies());
        dto.setStatus(book.getStatus().name());

        if (book.getAuthor() != null) {
            dto.setAuthorId(book.getAuthor().getId());
            dto.setAuthorName(book.getAuthor().getName());
        }
        if (book.getCategory() != null) {
            dto.setCategoryId(book.getCategory().getId());
            dto.setCategoryName(book.getCategory().getName());
        }

        return dto;
    }

    public Book toEntity(BookDTO dto) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setIsbn(dto.getIsbn());
        book.setDescription(dto.getDescription());
        book.setPublicationDate(dto.getPublicationDate());
        book.setPrice(dto.getPrice());
        book.setTotalCopies(dto.getTotalCopies() != null ? dto.getTotalCopies() : 0);
        book.setAvailableCopies(dto.getAvailableCopies() != null ? dto.getAvailableCopies() : 0);

        if (dto.getStatus() != null) {
            book.setStatus(Book.BookStatus.valueOf(dto.getStatus()));
        }

        return book;
    }

    public void updateEntity(Book book, BookDTO dto) {
        book.setTitle(dto.getTitle());
        book.setDescription(dto.getDescription());
        book.setPublicationDate(dto.getPublicationDate());
        book.setPrice(dto.getPrice());
        book.setTotalCopies(dto.getTotalCopies());
        book.setAvailableCopies(dto.getAvailableCopies());

        if (dto.getStatus() != null) {
            book.setStatus(Book.BookStatus.valueOf(dto.getStatus()));
        }
    }
}
