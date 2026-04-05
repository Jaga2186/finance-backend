package com.finance.backend.repository;

import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.entity.enums.Category;
import com.finance.backend.entity.enums.RecordType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    @Query("SELECT r FROM FinancialRecord r WHERE r.deletedAt IS NULL AND r.id = :id")
    Optional<FinancialRecord> findActiveById(@Param("id") Long id);

    @Query("""
        SELECT r FROM FinancialRecord r
        WHERE r.deletedAt IS NULL
        AND (:type IS NULL OR r.type = :type)
        AND (:category IS NULL OR r.category = :category)
        AND (:startDate IS NULL OR r.date >= :startDate)
        AND (:endDate IS NULL OR r.date <= :endDate)
        AND (:search IS NULL OR LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY r.date DESC, r.createdAt DESC
    """)
    Page<FinancialRecord> findAllWithFilters(
            @Param("type") RecordType type,
            @Param("category") Category category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.deletedAt IS NULL AND r.type = :type")
    BigDecimal sumByType(@Param("type") RecordType type);

    @Query("SELECT COUNT(r) FROM FinancialRecord r WHERE r.deletedAt IS NULL")
    long countActive();

    @Query("""
        SELECT r.category, COALESCE(SUM(r.amount), 0), COUNT(r)
        FROM FinancialRecord r
        WHERE r.deletedAt IS NULL
        GROUP BY r.category
        ORDER BY SUM(r.amount) DESC
    """)
    List<Object[]> getCategoryTotals();

    @Query("""
        SELECT YEAR(r.date), MONTH(r.date),
            COALESCE(SUM(CASE WHEN r.type = 'INCOME' THEN r.amount ELSE 0 END), 0),
            COALESCE(SUM(CASE WHEN r.type = 'EXPENSE' THEN r.amount ELSE 0 END), 0)
        FROM FinancialRecord r
        WHERE r.deletedAt IS NULL
        AND r.date >= :startDate
        GROUP BY YEAR(r.date), MONTH(r.date)
        ORDER BY YEAR(r.date) DESC, MONTH(r.date) DESC
    """)
    List<Object[]> getMonthlyTrends(@Param("startDate") LocalDate startDate);

    @Query("""
        SELECT r FROM FinancialRecord r JOIN FETCH r.createdBy
        WHERE r.deletedAt IS NULL
        ORDER BY r.createdAt DESC
        LIMIT :limit
    """)
    List<FinancialRecord> findRecentRecords(@Param("limit") int limit);
}
