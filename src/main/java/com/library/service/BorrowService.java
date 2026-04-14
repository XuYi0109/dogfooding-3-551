package com.library.service;

import com.library.dto.BorrowDTO;
import com.library.dto.BorrowRequestDTO;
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
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class BorrowService {

    private static final BigDecimal FINE_PER_DAY = new BigDecimal("0.50");

    @Inject
    BorrowRepository borrowRepository;

    @Inject
    BookRepository bookRepository;

    @Inject
    BorrowMapper borrowMapper;

    public List<BorrowDTO> findByUserId(Long userId) {
        return borrowRepository.findByUserId(userId).stream()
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
            throw new BusinessException("No available copies for book: " + book.getTitle());
        }

        List<Borrow> activeBorrows = borrowRepository.list("userId = ?1 and book.id = ?2 and status = ?3",
                request.getUserId(), request.getBookId(), Borrow.BorrowStatus.BORROWED);
        if (!activeBorrows.isEmpty()) {
            throw new BusinessException("User already has an active borrow for this book");
        }

        Borrow borrow = new Borrow();
        borrow.setUserId(request.getUserId());
        borrow.setBook(book);
        borrow.setBorrowDate(LocalDate.now());
        borrow.setDueDate(LocalDate.now().plusDays(request.getBorrowDays()));
        borrow.setStatus(Borrow.BorrowStatus.BORROWED);

        book.setAvailableCopies(book.getAvailableCopies() - 1);

        borrowRepository.persist(borrow);
        return borrowMapper.toDTO(borrow);
    }

    @Transactional
    public BorrowDTO returnBook(Long borrowId) {
        Borrow borrow = borrowRepository.findByIdOptional(borrowId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found with id: " + borrowId));

        if (borrow.getStatus() == Borrow.BorrowStatus.RETURNED) {
            throw new BusinessException("Book already returned");
        }

        borrow.setReturnDate(LocalDate.now());
        borrow.setStatus(Borrow.BorrowStatus.RETURNED);

        if (borrow.getReturnDate().isAfter(borrow.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(borrow.getDueDate(), borrow.getReturnDate());
            borrow.setFineAmount(FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays)));
        }

        Book book = borrow.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        return borrowMapper.toDTO(borrow);
    }

    public List<BorrowDTO> findAll() {
        return borrowRepository.listAll().stream()
                .map(borrowMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateOverdueStatus() {
        List<Borrow> overdueBorrows = borrowRepository.findOverdueBorrows();
        for (Borrow borrow : overdueBorrows) {
            borrow.setStatus(Borrow.BorrowStatus.OVERDUE);
        }
    }
}
