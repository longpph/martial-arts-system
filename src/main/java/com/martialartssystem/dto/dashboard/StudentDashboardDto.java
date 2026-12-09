package com.martialartssystem.dto.dashboard;

import com.martialartssystem.dto.booking.PrivateSessionDto;
import com.martialartssystem.dto.training.ClassSessionDto;

import java.math.BigDecimal;
import java.util.List;

public record StudentDashboardDto(
        String studentName,
        String studentCode,
        long activeEnrollmentsCount,
        long unpaidInvoicesCount,
        BigDecimal unpaidTotalAmount,
        long upcomingGroupSessionsCount,
        long upcomingPrivateSessionsCount,
        long activeBeltsCount,
        long openPromotionsCount,
        List<ClassSessionDto> nextGroupSessions,
        List<PrivateSessionDto> nextPrivateSessions
) {
}
