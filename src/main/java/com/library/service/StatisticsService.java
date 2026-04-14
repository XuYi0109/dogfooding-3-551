package com.library.service;

import com.library.dto.statistics.*;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.CategoryRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class StatisticsService {

    @Inject
    BorrowRecordRepository borrowRecordRepository;

    @Inject
    BookRepository bookRepository;

    @Inject
    CategoryRepository categoryRepository;

    @Inject
    EntityManager entityManager;

    public List<PopularBookDTO> getPopularBooks(Integer topN) {
        int limit = topN != null && topN > 0 ? topN : 10;

        String sql = """
            SELECT b.id as book_id, b.title as book_title, b.isbn as book_isbn,
                   a.name as author_name, c.name as category_name,
                   COUNT(br.id) as borrow_count
            FROM borrow_records br
            JOIN books b ON br.book_id = b.id
            LEFT JOIN authors a ON b.author_id = a.id
            LEFT JOIN categories c ON b.category_id = c.id
            GROUP BY b.id, b.title, b.isbn, a.name, c.name
            ORDER BY borrow_count DESC
            LIMIT ?1
            """;

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter(1, limit);

        List<Object[]> results = query.getResultList();
        List<PopularBookDTO> popularBooks = new ArrayList<>();

        for (Object[] row : results) {
            PopularBookDTO dto = new PopularBookDTO();
            dto.setBookId(((Number) row[0]).longValue());
            dto.setBookTitle((String) row[1]);
            dto.setBookIsbn((String) row[2]);
            dto.setAuthorName((String) row[3]);
            dto.setCategoryName((String) row[4]);
            dto.setBorrowCount(((Number) row[5]).longValue());
            popularBooks.add(dto);
        }

        return popularBooks;
    }

    public List<BorrowTrendDTO> getBorrowTrends(String period, Integer months) {
        int periodMonths = months != null && months > 0 ? months : 12;
        String dateFormat = "year-month".equals(period) ? "%Y-%m" : "%Y-%m-%d";

        String sql = """
            SELECT DATE_FORMAT(br.borrow_date, ?1) as period,
                   COUNT(CASE WHEN br.status != 'RETURNED' OR br.return_date IS NULL THEN 1 END) as borrow_count,
                   COUNT(CASE WHEN br.status = 'RETURNED' AND br.return_date IS NOT NULL THEN 1 END) as return_count,
                   COUNT(CASE WHEN br.status = 'OVERDUE' THEN 1 END) as overdue_count
            FROM borrow_records br
            WHERE br.borrow_date >= DATE_SUB(CURDATE(), INTERVAL ?2 MONTH)
            GROUP BY DATE_FORMAT(br.borrow_date, ?1)
            ORDER BY period
            """;

        Query query = entityManager.createNativeQuery(sql);
        query.setParameter(1, dateFormat);
        query.setParameter(2, periodMonths);

        List<Object[]> results = query.getResultList();
        List<BorrowTrendDTO> trends = new ArrayList<>();

        for (Object[] row : results) {
            BorrowTrendDTO dto = new BorrowTrendDTO();
            dto.setPeriod((String) row[0]);
            dto.setBorrowCount(row[1] != null ? ((Number) row[1]).longValue() : 0L);
            dto.setReturnCount(row[2] != null ? ((Number) row[2]).longValue() : 0L);
            dto.setOverdueCount(row[3] != null ? ((Number) row[3]).longValue() : 0L);
            trends.add(dto);
        }

        return trends;
    }

    public List<CategoryDistributionDTO> getCategoryDistribution() {
        String sql = """
            SELECT c.id as category_id, c.code as category_code, c.name as category_name,
                   COUNT(DISTINCT b.id) as book_count,
                   COUNT(br.id) as borrow_count
            FROM categories c
            LEFT JOIN books b ON c.id = b.category_id
            LEFT JOIN borrow_records br ON b.id = br.book_id
            GROUP BY c.id, c.code, c.name
            ORDER BY borrow_count DESC
            """;

        Query query = entityManager.createNativeQuery(sql);
        List<Object[]> results = query.getResultList();

        long totalBorrows = borrowRecordRepository.count();
        List<CategoryDistributionDTO> distribution = new ArrayList<>();

        for (Object[] row : results) {
            CategoryDistributionDTO dto = new CategoryDistributionDTO();
            dto.setCategoryId(((Number) row[0]).longValue());
            dto.setCategoryCode((String) row[1]);
            dto.setCategoryName((String) row[2]);
            dto.setBookCount(row[3] != null ? ((Number) row[3]).longValue() : 0L);
            dto.setBorrowCount(row[4] != null ? ((Number) row[4]).longValue() : 0L);

            if (totalBorrows > 0 && dto.getBorrowCount() > 0) {
                BigDecimal percentage = BigDecimal.valueOf(dto.getBorrowCount())
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(totalBorrows), 2, RoundingMode.HALF_UP);
                dto.setPercentage(percentage);
            } else {
                dto.setPercentage(BigDecimal.ZERO);
            }

            distribution.add(dto);
        }

        return distribution;
    }

    public LibraryStatisticsDTO getLibraryStatistics() {
        LibraryStatisticsDTO stats = new LibraryStatisticsDTO();

        stats.setTotalBooks(bookRepository.count());
        stats.setTotalBorrowRecords(borrowRecordRepository.count());
        stats.setActiveBorrowings(borrowRecordRepository.countByStatus(BorrowRecord.BorrowStatus.BORROWED));
        stats.setOverdueBorrowings(borrowRecordRepository.countByStatus(BorrowRecord.BorrowStatus.OVERDUE));

        String userSql = "SELECT COUNT(DISTINCT user_id) FROM borrow_records";
        Query userQuery = entityManager.createNativeQuery(userSql);
        Number userCount = (Number) userQuery.getSingleResult();
        stats.setTotalUsers(userCount != null ? userCount.longValue() : 0L);

        String feeSql = "SELECT SUM(overdue_fee) FROM borrow_records";
        Query feeQuery = entityManager.createNativeQuery(feeSql);
        Number totalFee = (Number) feeQuery.getSingleResult();
        stats.setTotalOverdueFees(totalFee != null ? BigDecimal.valueOf(totalFee.doubleValue()) : BigDecimal.ZERO);

        List<BorrowRecord> returnedRecords = borrowRecordRepository.listAll().stream()
                .filter(r -> r.getReturnDate() != null && r.getBorrowDate() != null)
                .collect(Collectors.toList());

        if (!returnedRecords.isEmpty()) {
            double avgDays = returnedRecords.stream()
                    .mapToLong(r -> ChronoUnit.DAYS.between(r.getBorrowDate(), r.getReturnDate()))
                    .average()
                    .orElse(0.0);
            stats.setAverageBorrowDuration(Math.round(avgDays * 100.0) / 100.0);
        } else {
            stats.setAverageBorrowDuration(0.0);
        }

        return stats;
    }
}
