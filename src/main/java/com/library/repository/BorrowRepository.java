package com.library.repository;

import com.library.entity.Borrow;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class BorrowRepository implements PanacheRepository<Borrow> {

    public List<Borrow> findByUserId(Long userId) {
        return list("userId", userId);
    }

    public List<Borrow> findByUserIdAndStatus(Long userId, Borrow.BorrowStatus status) {
        return list("userId = ?1 and status = ?2", userId, status);
    }

    public List<Borrow> findByBookId(Long bookId) {
        return list("book.id", bookId);
    }

    public Optional<Borrow> findActiveByUserIdAndBookId(Long userId, Long bookId) {
        return find("userId = ?1 and book.id = ?2 and status in (?3)", userId, bookId, 
                List.of(Borrow.BorrowStatus.BORROWED, Borrow.BorrowStatus.OVERDUE)).firstResultOptional();
    }

    public List<Borrow> findOverdueBorrows() {
        return list("status = ?1 and dueDate < ?2", Borrow.BorrowStatus.BORROWED, LocalDate.now());
    }

    public long countByBookId(Long bookId) {
        return count("book.id", bookId);
    }

    public List<Borrow> findByBorrowDateBetween(LocalDateTime start, LocalDateTime end) {
        return list("borrowDate between ?1 and ?2", start, end);
    }

    public List<Borrow> findByReturnDateBetween(LocalDateTime start, LocalDateTime end) {
        return list("returnDate between ?1 and ?2", start, end);
    }
}
