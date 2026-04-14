package com.library.mapper;

import com.library.dto.BorrowDTO;
import com.library.entity.Borrow;
import jakarta.enterprise.context.ApplicationScoped;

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

        if (borrow.getBook() != null) {
            dto.setBookId(borrow.getBook().getId());
            dto.setBookTitle(borrow.getBook().getTitle());
            dto.setBookIsbn(borrow.getBook().getIsbn());
        }

        return dto;
    }

    public Borrow toEntity(BorrowDTO dto) {
        Borrow borrow = new Borrow();
        borrow.setUserId(dto.getUserId());
        borrow.setBorrowDate(dto.getBorrowDate());
        borrow.setDueDate(dto.getDueDate());
        borrow.setReturnDate(dto.getReturnDate());
        
        if (dto.getStatus() != null) {
            borrow.setStatus(Borrow.BorrowStatus.valueOf(dto.getStatus()));
        }
        
        borrow.setFineAmount(dto.getFineAmount());
        
        return borrow;
    }
}
