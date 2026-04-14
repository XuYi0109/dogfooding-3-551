package com.library.service;

import com.library.dto.BorrowTrendDTO;
import com.library.dto.CategoryRatioDTO;
import com.library.dto.PopularBookDTO;
import com.library.entity.Borrow;
import com.library.repository.BorrowRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class StatisticsService {

    @Inject
    BorrowRepository borrowRepository;

    public List<PopularBookDTO> getPopularBooks(int topN) {
        List<Borrow> allBorrows = borrowRepository.listAll();

        Map<Long, Long> bookBorrowCounts = allBorrows.stream()
                .collect(Collectors.groupingBy(borrow -> borrow.getBook().getId(), Collectors.counting()));

        int rank = 1;
        List<PopularBookDTO> result = new ArrayList<>();

        bookBorrowCounts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(topN)
                .forEach(entry -> {
                    Borrow borrow = allBorrows.stream()
                            .filter(b -> b.getBook().getId().equals(entry.getKey()))
                            .findFirst()
                            .orElseThrow();

                    PopularBookDTO dto = new PopularBookDTO();
                    dto.setBookId(borrow.getBook().getId());
                    dto.setBookTitle(borrow.getBook().getTitle());
                    dto.setIsbn(borrow.getBook().getIsbn());
                    dto.setBorrowCount(entry.getValue());
                    dto.setRank(rank++);
                    result.add(dto);
                });

        return result;
    }

    public List<BorrowTrendDTO> getBorrowTrendByDay(int days) {
        LocalDateTime start = LocalDate.now().minusDays(days).atStartOfDay();
        LocalDateTime end = LocalDateTime.now();

        List<Borrow> borrows = borrowRepository.findByBorrowDateBetween(start, end);
        List<Borrow> returns = borrowRepository.findByReturnDateBetween(start, end);

        Map<LocalDate, Long> borrowCounts = borrows.stream()
                .collect(Collectors.groupingBy(
                        borrow -> borrow.getBorrowDate().toLocalDate(),
                        Collectors.counting()
                ));

        Map<LocalDate, Long> returnCounts = returns.stream()
                .filter(r -> r.getReturnDate() != null)
                .collect(Collectors.groupingBy(
                        borrow -> borrow.getReturnDate().toLocalDate(),
                        Collectors.counting()
                ));

        List<BorrowTrendDTO> result = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            BorrowTrendDTO dto = new BorrowTrendDTO();
            dto.setDate(date);
            dto.setPeriod(date.toString());
            dto.setBorrowCount(borrowCounts.getOrDefault(date, 0L));
            dto.setReturnCount(returnCounts.getOrDefault(date, 0L));
            result.add(dto);
        }

        return result;
    }

    public List<BorrowTrendDTO> getBorrowTrendByMonth(int months) {
        LocalDateTime start = LocalDate.now().minusMonths(months).withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = LocalDateTime.now();

        List<Borrow> borrows = borrowRepository.findByBorrowDateBetween(start, end);

        Map<String, Long> borrowCounts = borrows.stream()
                .collect(Collectors.groupingBy(
                        borrow -> {
                            LocalDate date = borrow.getBorrowDate().toLocalDate();
                            return date.getYear() + "-" + String.format("%02d", date.getMonthValue());
                        },
                        Collectors.counting()
                ));

        List<BorrowTrendDTO> result = new ArrayList<>();
        for (int i = months - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusMonths(i).withDayOfMonth(1);
            String period = date.getYear() + "-" + String.format("%02d", date.getMonthValue());
            BorrowTrendDTO dto = new BorrowTrendDTO();
            dto.setDate(date);
            dto.setPeriod(period);
            dto.setBorrowCount(borrowCounts.getOrDefault(period, 0L));
            dto.setReturnCount(0L);
            result.add(dto);
        }

        return result;
    }

    public List<CategoryRatioDTO> getCategoryRatio() {
        List<Borrow> allBorrows = borrowRepository.listAll();
        long totalBorrows = allBorrows.size();

        Map<Long, Long> categoryBorrowCounts = allBorrows.stream()
                .filter(b -> b.getBook().getCategory() != null)
                .collect(Collectors.groupingBy(
                        borrow -> borrow.getBook().getCategory().getId(),
                        Collectors.counting()
                ));

        List<CategoryRatioDTO> result = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : categoryBorrowCounts.entrySet()) {
            Borrow borrow = allBorrows.stream()
                    .filter(b -> b.getBook().getCategory() != null && b.getBook().getCategory().getId().equals(entry.getKey()))
                    .findFirst()
                    .orElseThrow();

            CategoryRatioDTO dto = new CategoryRatioDTO();
            dto.setCategoryId(borrow.getBook().getCategory().getId());
            dto.setCategoryName(borrow.getBook().getCategory().getName());
            dto.setBorrowCount(entry.getValue());
            dto.setRatio(totalBorrows > 0
                    ? BigDecimal.valueOf(entry.getValue() * 100.0 / totalBorrows).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO);
            result.add(dto);
        }

        result.sort((a, b) -> b.getBorrowCount().compareTo(a.getBorrowCount()));
        return result;
    }
}
