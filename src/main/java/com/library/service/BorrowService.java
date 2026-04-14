package com.library.service;

import com.library.dto.BorrowDTO;
import com.library.dto.BorrowRequestDTO;
import com.library.dto.ReturnResponseDTO;
import com.library.entity.Book;
import com.library.entity.Borrow;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.mapper.BorrowMapper;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class BorrowService {

    @Inject
    BorrowRepository borrowRepository;

    @Inject
    BookRepository bookRepository;

    @Inject
    BorrowMapper borrowMapper;

    private static final BigDecimal DAILY_FINE_RATE = new BigDecimal("0.5");

    public List<BorrowDTO> findByUserId(Long userId) {
        return borrowRepository.findByUserId(userId).stream()
                .map(borrowMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<BorrowDTO> findActiveByUserId(Long userId) {
        return borrowRepository.findByUserIdAndStatus(userId, Borrow.BorrowStatus.BORROWED).stream()
                .map(borrowMapper::toDTO)
                .collect(Collectors.toList());
    }

    public BorrowDTO findById(Long id) {
        Borrow borrow = borrowRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found with id: " + id));
        return borrowMapper.toDTO(borrow);
    }

    @Transactional
    public BorrowDTO createBorrow(BorrowRequestDTO request) {
        Book book = bookRepository.findByIdOptional(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + request.getBookId()));

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException("Book is not available for borrowing");
        }

        if (borrowRepository.findActiveByUserIdAndBookId(request.getUserId(), request.getBookId()).isPresent()) {
            throw new BusinessException("User has already borrowed this book and not returned yet");
        }

        Borrow borrow = new Borrow();
        borrow.setUserId(request.getUserId());
        borrow.setBook(book);
        borrow.setBorrowDate(LocalDateTime.now());
        borrow.setDueDate(LocalDate.now().plusDays(request.getBorrowDays()));
        borrow.setStatus(Borrow.BorrowStatus.BORROWED);
        borrow.setFineAmount(BigDecimal.ZERO);
        borrow.setFinePaid(false);

        book.setAvailableCopies(book.getAvailableCopies() - 1);

        borrowRepository.persist(borrow);
        return borrowMapper.toDTO(borrow);
    }

    @Transactional
    public ReturnResponseDTO returnBook(Long id) {
        Borrow borrow = borrowRepository.findByIdOptional(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found with id: " + id));

        if (borrow.getStatus() == Borrow.BorrowStatus.RETURNED) {
            throw new BusinessException("Book has already been returned");
        }

        Book book = borrow.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        borrow.setReturnDate(LocalDateTime.now());
        borrow.setStatus(Borrow.BorrowStatus.RETURNED);

        long overdueDays = calculateOverdueDays(borrow);
        BigDecimal fineAmount = calculateFine(overdueDays);
        borrow.setFineAmount(fineAmount);

        ReturnResponseDTO response = new ReturnResponseDTO();
        response.setBorrowId(id);
        response.setReturnDate(borrow.getReturnDate());
        response.setOverdueDays(overdueDays);
        response.setFineAmount(fineAmount);

        if (overdueDays > 0) {
            response.setMessage("Book returned with overdue. Fine: " + fineAmount);
        } else {
            response.setMessage("Book returned successfully");
        }

        return response;
    }

    private long calculateOverdueDays(Borrow borrow) {
        LocalDate returnDate = borrow.getReturnDate().toLocalDate();
        if (returnDate.isAfter(borrow.getDueDate())) {
            return ChronoUnit.DAYS.between(borrow.getDueDate(), returnDate);
        }
        return 0;
    }

    private BigDecimal calculateFine(long overdueDays) {
        if (overdueDays <= 0) {
            return BigDecimal.ZERO;
        }
        return DAILY_FINE_RATE.multiply(BigDecimal.valueOf(overdueDays));
    }

    @Transactional
    public void checkAndUpdateOverdueStatus() {
        List<Borrow> overdueBorrows = borrowRepository.findOverdueBorrows();
        for (Borrow borrow : overdueBorrows) {
            borrow.setStatus(Borrow.BorrowStatus.OVERDUE);
        }
    }
}
