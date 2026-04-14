package com.library.repository;

import com.library.entity.Borrow;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class BorrowRepository implements PanacheRepository<Borrow> {

    public List<Borrow> findByUserId(Long userId) {
        return list("userId", userId);
    }

    public List<Borrow> findByBookId(Long bookId) {
        return list("book.id", bookId);
    }

    public List<Borrow> findByStatus(Borrow.BorrowStatus status) {
        return list("status", status);
    }

    public List<Borrow> findOverdueBorrows() {
        return list("status = ?1 and dueDate < ?2", Borrow.BorrowStatus.BORROWED, LocalDate.now());
    }

    public Long countBorrowsByBookId(Long bookId) {
        return count("book.id", bookId);
    }

    public Long countBorrowsByDateRange(LocalDate startDate, LocalDate endDate) {
        return count("borrowDate between ?1 and ?2", startDate, endDate);
    }

    public Long countReturnsByDateRange(LocalDate startDate, LocalDate endDate) {
        return count("returnDate between ?1 and ?2", startDate, endDate);
    }

    public List<Borrow> findBorrowsByDateRange(LocalDate startDate, LocalDate endDate) {
        return list("borrowDate between ?1 and ?2", startDate, endDate);
    }
}
