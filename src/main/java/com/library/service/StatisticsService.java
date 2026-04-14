package com.library.service;

import com.library.dto.BorrowTrendDTO;
import com.library.dto.CategoryStatDTO;
import com.library.dto.TopBookDTO;
import com.library.entity.Borrow;
import com.library.repository.BorrowRepository;
import com.library.repository.CategoryRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class StatisticsService {

    @Inject
    BorrowRepository borrowRepository;

    @Inject
    CategoryRepository categoryRepository;

    public List<TopBookDTO> getTopBooks(int limit) {
        List<Borrow> allBorrows = borrowRepository.listAll();

        Map<Long, Long> borrowCountByBook = allBorrows.stream()
                .collect(Collectors.groupingBy(b -> b.getBook().getId(), Collectors.counting()));

        return allBorrows.stream()
                .collect(Collectors.groupingBy(Borrow::getBook))
                .entrySet().stream()
                .map(entry -> {
                    var book = entry.getKey();
                    TopBookDTO dto = new TopBookDTO();
                    dto.setBookId(book.getId());
                    dto.setBookTitle(book.getTitle());
                    dto.setIsbn(book.getIsbn());
                    dto.setBorrowCount(borrowCountByBook.getOrDefault(book.getId(), 0L));
                    if (book.getAuthor() != null) {
                        dto.setAuthorName(book.getAuthor().getName());
                    }
                    return dto;
                })
                .distinct()
                .sorted(Comparator.comparingLong(TopBookDTO::getBorrowCount).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<BorrowTrendDTO> getBorrowTrend(LocalDate startDate, LocalDate endDate) {
        List<BorrowTrendDTO> trends = new ArrayList<>();
        List<Borrow> borrows = borrowRepository.findBorrowsByDateRange(startDate, endDate);

        Map<LocalDate, Long> borrowCountByDate = borrows.stream()
                .collect(Collectors.groupingBy(Borrow::getBorrowDate, Collectors.counting()));

        Map<LocalDate, Long> returnCountByDate = borrows.stream()
                .filter(b -> b.getReturnDate() != null)
                .collect(Collectors.groupingBy(Borrow::getReturnDate, Collectors.counting()));

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            BorrowTrendDTO dto = new BorrowTrendDTO();
            dto.setDate(current);
            dto.setBorrowCount(borrowCountByDate.getOrDefault(current, 0L));
            dto.setReturnCount(returnCountByDate.getOrDefault(current, 0L));
            trends.add(dto);
            current = current.plusDays(1);
        }

        return trends;
    }

    public List<CategoryStatDTO> getCategoryStats() {
        List<Borrow> allBorrows = borrowRepository.listAll();
        long totalBorrows = allBorrows.size();

        if (totalBorrows == 0) {
            return new ArrayList<>();
        }

        Map<Long, Long> borrowCountByCategory = allBorrows.stream()
                .filter(b -> b.getBook().getCategory() != null)
                .collect(Collectors.groupingBy(b -> b.getBook().getCategory().getId(), Collectors.counting()));

        return allBorrows.stream()
                .filter(b -> b.getBook().getCategory() != null)
                .map(b -> b.getBook().getCategory())
                .distinct()
                .map(category -> {
                    CategoryStatDTO dto = new CategoryStatDTO();
                    dto.setCategoryId(category.getId());
                    dto.setCategoryName(category.getName());
                    long count = borrowCountByCategory.getOrDefault(category.getId(), 0L);
                    dto.setBorrowCount(count);
                    dto.setPercentage((count * 100.0) / totalBorrows);
                    return dto;
                })
                .sorted(Comparator.comparingLong(CategoryStatDTO::getBorrowCount).reversed())
                .collect(Collectors.toList());
    }
}
