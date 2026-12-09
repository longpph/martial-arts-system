package com.martialartssystem.dto.dashboard;

import com.martialartssystem.dto.finance.InvoiceSummaryDto;
import com.martialartssystem.dto.progression.TrialRequestDto;
import com.martialartssystem.dto.training.ClassSessionDto;

import java.math.BigDecimal;
import java.util.List;

public record StaffDashboardDto(
        long newTrialRequestsCount,
        long unpaidInvoicesCount,
        BigDecimal unpaidTotalAmount,
        long todaySessionsCount,
        long activeEnrollmentsCount,
        List<ClassSessionDto> todaySessions,
        List<InvoiceSummaryDto> recentUnpaidInvoices,
        List<TrialRequestDto> recentNewTrials
) {
}
