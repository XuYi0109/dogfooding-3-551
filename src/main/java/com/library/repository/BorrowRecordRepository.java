package com.library.repository;

import com.library.entity.BorrowRecord;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class BorrowRecordRepository implements PanacheRepository<BorrowRecord> {

    public List<BorrowRecord> findByUserId(Long userId) {
        return list("userId", userId);
    }

    public List<BorrowRecord> findByBookId(Long bookId) {
        return list("book.id", bookId);
    }

    public List<BorrowRecord> findByUserIdAndStatus(Long userId, BorrowRecord.BorrowStatus status) {
        return list("userId = ?1 and status = ?2", userId, status);
    }

    public List<BorrowRecord> findActiveByUserId(Long userId) {
        return list("userId = ?1 and status = ?2", userId, BorrowRecord.BorrowStatus.BORROWED);
    }

    public List<BorrowRecord> findOverdueRecords(LocalDate currentDate) {
        return list("status = ?1 and dueDate < ?2", BorrowRecord.BorrowStatus.BORROWED, currentDate);
    }

    public List<BorrowRecord> findByBorrowDateBetween(LocalDate startDate, LocalDate endDate) {
        return list("borrowDate between ?1 and ?2", startDate, endDate);
    }

    public long countByBookId(Long bookId) {
        return count("book.id", bookId);
    }

    public long countByStatus(BorrowRecord.BorrowStatus status) {
        return count("status", status);
    }
}
