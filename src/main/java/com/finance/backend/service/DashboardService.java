package com.finance.backend.service;

import com.finance.backend.dto.response.*;
import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.entity.enums.Category;
import com.finance.backend.entity.enums.RecordType;
import com.finance.backend.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final FinancialRecordRepository recordRepository;

    public DashboardSummaryResponse getSummary() {
        BigDecimal totalIncome = recordRepository.sumByType(RecordType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumByType(RecordType.EXPENSE);
        BigDecimal netBalance = totalIncome.subtract(totalExpenses);
        long totalRecords = recordRepository.countActive();

        List<CategoryTotal> categoryTotals = getCategoryTotals();
        List<RecordResponse> recentActivity = getRecentActivity(5);

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .totalRecords(totalRecords)
                .categoryTotals(categoryTotals)
                .recentActivity(recentActivity)
                .build();
    }

    public List<CategoryTotal> getCategoryTotals() {
        return recordRepository.getCategoryTotals().stream()
                .map(row -> CategoryTotal.builder()
                        .category((Category) row[0])
                        .totalAmount((BigDecimal) row[1])
                        .count((Long) row[2])
                        .build())
                .toList();
    }

    public List<MonthlyTrendResponse> getMonthlyTrends(int months) {
        LocalDate startDate = LocalDate.now().minusMonths(months);
        return recordRepository.getMonthlyTrends(startDate).stream()
                .map(row -> {
                    BigDecimal income = (BigDecimal) row[2];
                    BigDecimal expenses = (BigDecimal) row[3];
                    return MonthlyTrendResponse.builder()
                            .year((Integer) row[0])
                            .month((Integer) row[1])
                            .totalIncome(income)
                            .totalExpenses(expenses)
                            .netBalance(income.subtract(expenses))
                            .build();
                })
                .toList();
    }

    public List<RecordResponse> getRecentActivity(int limit) {
        List<FinancialRecord> records = recordRepository.findRecentRecords(limit);
        return records.stream()
                .map(RecordResponse::from)
                .toList();
    }
}
