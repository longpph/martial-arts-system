package com.martialartssystem.controller.api;

import com.martialartssystem.dto.dashboard.RevenueReportDto;
import com.martialartssystem.service.dashboard.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint trả dữ liệu thống kê doanh thu theo tháng và bộ môn cho Quản trị viên.
 */
@RestController
@RequestMapping("/api/v1/admin/reports")
public class AdminReportApiController {

    private final DashboardService dashboardService;

    public AdminReportApiController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/revenue")
    @PreAuthorize("hasRole('ADMIN')")
    public RevenueReportDto revenueReport() {
        return dashboardService.getRevenueReport();
    }
}
