package com.library.mapper;

import com.library.dto.BorrowDTO;
import com.library.entity.Borrow;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@ApplicationScoped
public class BorrowMapper {

    public BorrowDTO toDTO(Borrow borrow) {
        BorrowDTO dto = new BorrowDTO();
        dto.setId(borrow.getId());
        dto.setUserId(borrow.getUserId());
        dto.setBorrowDate(borrow.getBorrowDate());
        dto.setDueDate(borrow.getDueDate());
        dto.setReturnDate(borrow.getReturnDate());
        dto.setStatus(borrow.getStatus().name());
        dto.setFineAmount(borrow.getFineAmount());
        dto.setFinePaid(borrow.getFinePaid());

        if (borrow.getBook() != null) {
            dto.setBookId(borrow.getBook().getId());
            dto.setBookTitle(borrow.getBook().getTitle());
            dto.setBookIsbn(borrow.getBook().getIsbn());
        }

        LocalDate actualReturnDate = borrow.getReturnDate() != null ? borrow.getReturnDate().toLocalDate() : LocalDate.now();
        if (actualReturnDate.isAfter(borrow.getDueDate())) {
            dto.setOverdueDays(ChronoUnit.DAYS.between(borrow.getDueDate(), actualReturnDate));
        } else {
            dto.setOverdueDays(0L);
        }

        return dto;
    }
}
