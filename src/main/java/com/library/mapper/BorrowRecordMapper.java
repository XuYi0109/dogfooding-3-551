package com.library.mapper;

import com.library.dto.BorrowRecordDTO;
import com.library.entity.BorrowRecord;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BorrowRecordMapper {

    public BorrowRecordDTO toDTO(BorrowRecord record) {
        if (record == null) {
            return null;
        }

        BorrowRecordDTO dto = new BorrowRecordDTO();
        dto.setId(record.getId());
        dto.setUserId(record.getUserId());

        if (record.getBook() != null) {
            dto.setBookId(record.getBook().getId());
            dto.setBookTitle(record.getBook().getTitle());
            dto.setBookIsbn(record.getBook().getIsbn());
        }

        dto.setBorrowDate(record.getBorrowDate());
        dto.setDueDate(record.getDueDate());
        dto.setReturnDate(record.getReturnDate());
        dto.setStatus(record.getStatus().name());
        dto.setOverdueDays(record.getOverdueDays());
        dto.setOverdueFee(record.getOverdueFee());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setUpdatedAt(record.getUpdatedAt());

        return dto;
    }

    public BorrowRecord toEntity(BorrowRecordDTO dto) {
        if (dto == null) {
            return null;
        }

        BorrowRecord record = new BorrowRecord();
        record.setId(dto.getId());
        record.setUserId(dto.getUserId());
        record.setBorrowDate(dto.getBorrowDate());
        record.setDueDate(dto.getDueDate());
        record.setReturnDate(dto.getReturnDate());
        record.setOverdueDays(dto.getOverdueDays());
        record.setOverdueFee(dto.getOverdueFee());

        if (dto.getStatus() != null) {
            record.setStatus(BorrowRecord.BorrowStatus.valueOf(dto.getStatus()));
        }

        return record;
    }
}
