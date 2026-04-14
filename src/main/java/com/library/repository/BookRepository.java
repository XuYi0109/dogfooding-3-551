package com.library.repository;

import com.library.entity.Book;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class BookRepository implements PanacheRepository<Book> {

    public Optional<Book> findByIsbn(String isbn) {
        return find("isbn", isbn).firstResultOptional();
    }

    public List<Book> findByTitleContaining(String title) {
        return list("title like ?1", "%" + title + "%");
    }

    public List<Book> findByAuthorId(Long authorId) {
        return list("author.id", authorId);
    }

    public List<Book> findByCategoryId(Long categoryId) {
        return list("category.id", categoryId);
    }

    public List<Book> findAvailableBooks() {
        return list("availableCopies > 0");
    }
}
