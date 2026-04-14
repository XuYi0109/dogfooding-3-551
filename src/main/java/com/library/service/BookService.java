package com.library.service;

import com.library.dto.BookDTO;
import com.library.entity.Book;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.BookMapper;
import com.library.repository.AuthorRepository;
import com.library.repository.BookRepository;
import com.library.repository.CategoryRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class BookService {

    @Inject
    BookRepository bookRepository;

    @Inject
    AuthorRepository authorRepository;

    @Inject
    CategoryRepository categoryRepository;

    @Inject
    BookMapper bookMapper;

    public List<BookDTO> findAll() {
        return bookRepository.listAll().stream()
                .map(bookMapper::toDTO)
                .collect(Collectors.toList());
    }

    public BookDTO findById(Long id) {
        Book book = bookRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return bookMapper.toDTO(book);
    }

    public List<BookDTO> searchByTitle(String title) {
        return bookRepository.findByTitleContaining(title).stream()
                .map(bookMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<BookDTO> findByAuthor(Long authorId) {
        return bookRepository.findByAuthorId(authorId).stream()
                .map(bookMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<BookDTO> findByCategory(Long categoryId) {
        return bookRepository.findByCategoryId(categoryId).stream()
                .map(bookMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public BookDTO create(BookDTO bookDTO) {
        if (bookRepository.findByIsbn(bookDTO.getIsbn()).isPresent()) {
            throw new BusinessException("Book with ISBN " + bookDTO.getIsbn() + " already exists");
        }

        Book book = bookMapper.toEntity(bookDTO);

        if (bookDTO.getAuthorId() != null) {
            book.setAuthor(authorRepository.findByIdOptional(bookDTO.getAuthorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Author not found")));
        }

        if (bookDTO.getCategoryId() != null) {
            book.setCategory(categoryRepository.findByIdOptional(bookDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found")));
        }

        bookRepository.persist(book);
        return bookMapper.toDTO(book);
    }

    @Transactional
    public BookDTO update(Long id, BookDTO bookDTO) {
        Book book = bookRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        bookMapper.updateEntity(book, bookDTO);

        if (bookDTO.getAuthorId() != null) {
            book.setAuthor(authorRepository.findByIdOptional(bookDTO.getAuthorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Author not found")));
        }

        if (bookDTO.getCategoryId() != null) {
            book.setCategory(categoryRepository.findByIdOptional(bookDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found")));
        }

        return bookMapper.toDTO(book);
    }

    @Transactional
    public void delete(Long id) {
        Book book = bookRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        bookRepository.delete(book);
    }
}
