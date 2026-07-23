package vrms.project.controller;


import vrms.project.ApiResponse.*;
import vrms.project.service.ReportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * BASE URL : /api/v1/admin/reports
 * AUTH     : Bearer {token}  (ROLE_ADMIN only)
 *
 * Endpoints:
 *  GET /api/v1/admin/reports/dashboard            → Full dashboard stats
 *  GET /api/v1/admin/reports/revenue?from=&to=    → Revenue report (daily breakdown)
 *  GET /api/v1/admin/reports/revenue/today        → Today's revenue quick view
 *  GET /api/v1/admin/reports/revenue/monthly?month=&year= → Monthly revenue
 */
@RestController
@RequestMapping("/api/v1/admin/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "A6. Admin – Reports & Analytics", description = "Dashboard stats, daily/monthly revenue, booking counts, top services")
@SecurityRequirement(name = "bearerAuth")
public class AdminReportController {

    private final ReportService reportService;

    /* ── DASHBOARD STATS ─────────────────────────────────────────────────── */
    @GetMapping("/dashboard")
    @Operation(summary = "Full admin dashboard statistics",
               description = "Returns: total customers, bookings per status, today's revenue, monthly revenue, " +
                             "total revenue, available mechanics, open complaints, top 5 services")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboard() {
        return ResponseEntity.ok(
                ApiResponse.success("Dashboard statistics", reportService.getDashboardStats()));
    }

    /* ── REVENUE REPORT (DATE RANGE) ─────────────────────────────────────── */
    @GetMapping("/revenue")
    @Operation(summary = "Revenue report with daily breakdown",
               description = "Query params: from (YYYY-MM-DD), to (YYYY-MM-DD). " +
                             "Returns total revenue, total bookings, completed bookings, and daily breakdown.")
    public ResponseEntity<ApiResponse<RevenueReportResponse>> getRevenueReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(
                ApiResponse.success("Revenue report", reportService.getRevenueReport(from, to)));
    }

    /* ── TODAY'S REVENUE ─────────────────────────────────────────────────── */
    @GetMapping("/revenue/today")
    @Operation(summary = "Quick view – today's revenue and booking count")
    public ResponseEntity<ApiResponse<RevenueReportResponse>> getTodayRevenue() {
        LocalDate today = LocalDate.now();
        return ResponseEntity.ok(
                ApiResponse.success("Today's revenue", reportService.getRevenueReport(today, today)));
    }

    /* ── MONTHLY REVENUE ─────────────────────────────────────────────────── */
    @GetMapping("/revenue/monthly")
    @Operation(summary = "Monthly revenue report",
               description = "Query params: month (1-12), year (e.g. 2024)")
    public ResponseEntity<ApiResponse<RevenueReportResponse>> getMonthlyRevenue(
            @RequestParam int month,
            @RequestParam int year) {
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to   = from.withDayOfMonth(from.lengthOfMonth());
        return ResponseEntity.ok(
                ApiResponse.success("Monthly revenue report", reportService.getRevenueReport(from, to)));
    }
}
