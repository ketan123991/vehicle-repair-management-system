package vrms.project.service;


import vrms.project.ApiResponse.*;

import java.time.LocalDate;


public interface ReportService {
    DashboardStatsResponse getDashboardStats();
    RevenueReportResponse getRevenueReport(LocalDate from, LocalDate to);
}