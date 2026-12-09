package com.martialartssystem.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record RevenueReportDto(
        BigDecimal totalPaidRevenue,
        BigDecimal currentMonthRevenue,
        BigDecimal unpaidOutstandingAmount,
        List<MonthlyRevenueItem> monthlyBreakdown,
        List<MartialArtRevenueItem> martialArtBreakdown
) {
    public record MonthlyRevenueItem(
            String yearMonthLabel,
            BigDecimal revenue,
            long invoiceCount,
            int barPercent
    ) {
    }

    public record MartialArtRevenueItem(
            String martialArtName,
            BigDecimal revenue,
            long invoiceCount,
            int barPercent
    ) {
    }
}
