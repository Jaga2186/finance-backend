package com.finance.backend.controller;

import com.finance.backend.dto.response.*;
import com.finance.backend.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Dashboard", description = "Summary and analytics endpoints for the finance dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @Operation(summary = "Get dashboard summary",
            description = "Analyst/Admin: Get overview with total income, expenses, net balance, category breakdown, and recent activity")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary() {
        DashboardSummaryResponse summary = dashboardService.getSummary();
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @GetMapping("/category-totals")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @Operation(summary = "Get category-wise totals",
            description = "Analyst/Admin: Get total amounts grouped by category")
    public ResponseEntity<ApiResponse<List<CategoryTotal>>> getCategoryTotals() {
        List<CategoryTotal> totals = dashboardService.getCategoryTotals();
        return ResponseEntity.ok(ApiResponse.success(totals));
    }

    @GetMapping("/trends")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @Operation(summary = "Get monthly trends",
            description = "Analyst/Admin: Get income vs expense trends over the past N months")
    public ResponseEntity<ApiResponse<List<MonthlyTrendResponse>>> getMonthlyTrends(
            @Parameter(description = "Number of months to look back (default: 12)")
            @RequestParam(defaultValue = "12") int months) {
        List<MonthlyTrendResponse> trends = dashboardService.getMonthlyTrends(months);
        return ResponseEntity.ok(ApiResponse.success(trends));
    }

    @GetMapping("/recent")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')")
    @Operation(summary = "Get recent activity",
            description = "Get the most recent financial records")
    public ResponseEntity<ApiResponse<List<RecordResponse>>> getRecentActivity(
            @Parameter(description = "Number of recent records (default: 10)")
            @RequestParam(defaultValue = "10") int limit) {
        List<RecordResponse> recent = dashboardService.getRecentActivity(limit);
        return ResponseEntity.ok(ApiResponse.success(recent));
    }
}
