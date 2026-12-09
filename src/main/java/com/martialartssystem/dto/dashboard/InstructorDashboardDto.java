package com.martialartssystem.dto.dashboard;

import com.martialartssystem.dto.booking.PrivateSessionDto;
import com.martialartssystem.dto.progression.RatingSummaryDto;
import com.martialartssystem.dto.training.ClassSessionDto;

import java.util.List;

public record InstructorDashboardDto(
        String instructorName,
        String instructorCode,
        String avatarUrl,
        String portraitUrl,
        long upcomingGroupSessionsCount,
        long pendingPrivateRequestsCount,
        long confirmedPrivateSessionsCount,
        long eligiblePromotionCandidatesCount,
        RatingSummaryDto ratingSummary,
        List<ClassSessionDto> upcomingGroupSessions,
        List<PrivateSessionDto> pendingPrivateSessions
) {
}
