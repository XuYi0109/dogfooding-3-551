package com.library.service;

import com.library.dto.BorrowRecordDTO;
import com.library.dto.CreateBorrowRequest;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.BorrowRecordMapper;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class BorrowService {

    @Inject
    BorrowRecordRepository borrowRecordRepository;

    @Inject
    BookRepository bookRepository;

    @Inject
    BorrowRecordMapper borrowRecordMapper;

    private static final BigDecimal OVERDUE_FEE_PER_DAY = new BigDecimal("0.50");
    private static final int MAX_BORROW_DAYS = 60;

    @Transactional
    public BorrowRecordDTO createBorrowRecord(CreateBorrowRequest request) {
        Book book = bookRepository.findByIdOptional(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + request.getBookId()));

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException("Book is not available for borrowing");
        }

        int borrowDays = request.getBorrowDays() != null ? request.getBorrowDays() : 30;
        if (borrowDays > MAX_BORROW_DAYS) {
            throw new BusinessException("Borrow period cannot exceed " + MAX_BORROW_DAYS + " days");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.persist(book);

        BorrowRecord record = new BorrowRecord();
        record.setUserId(request.getUserId());
        record.setBook(book);
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(borrowDays));
        record.setStatus(BorrowRecord.BorrowStatus.BORROWED);

        borrowRecordRepository.persist(record);

        return borrowRecordMapper.toDTO(record);
    }

    @Transactional
    public BorrowRecordDTO returnBook(Long recordId) {
        BorrowRecord record = borrowRecordRepository.findByIdOptional(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found with id: " + recordId));

        if (record.getStatus() == BorrowRecord.BorrowStatus.RETURNED) {
            throw new BusinessException("Book has already been returned");
        }

        LocalDate returnDate = LocalDate.now();
        record.setReturnDate(returnDate);
        record.setStatus(BorrowRecord.BorrowStatus.RETURNED);

        if (returnDate.isAfter(record.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), returnDate);
            record.setOverdueDays((int) overdueDays);
            record.setOverdueFee(OVERDUE_FEE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays))
                    .setScale(2, RoundingMode.HALF_UP));
        }

        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.persist(book);

        borrowRecordRepository.persist(record);

        return borrowRecordMapper.toDTO(record);
    }

    public List<BorrowRecordDTO> findByUserId(Long userId) {
        return borrowRecordRepository.findByUserId(userId).stream()
                .map(borrowRecordMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<BorrowRecordDTO> findActiveByUserId(Long userId) {
        return borrowRecordRepository.findActiveByUserId(userId).stream()
                .map(borrowRecordMapper::toDTO)
                .collect(Collectors.toList());
    }

    public BorrowRecordDTO findById(Long id) {
        BorrowRecord record = borrowRecordRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found with id: " + id));
        return borrowRecordMapper.toDTO(record);
    }

    public List<BorrowRecordDTO> findAll() {
        return borrowRecordRepository.listAll().stream()
                .map(borrowRecordMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateOverdueStatus() {
        LocalDate today = LocalDate.now();
        List<BorrowRecord> overdueRecords = borrowRecordRepository.findOverdueRecords(today);

        for (BorrowRecord record : overdueRecords) {
            record.setStatus(BorrowRecord.BorrowStatus.OVERDUE);
            long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), today);
            record.setOverdueDays((int) overdueDays);
            record.setOverdueFee(OVERDUE_FEE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays))
                    .setScale(2, RoundingMode.HALF_UP));
            borrowRecordRepository.persist(record);
        }
    }
}
