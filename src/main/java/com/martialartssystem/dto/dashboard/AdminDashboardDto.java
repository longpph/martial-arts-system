package com.martialartssystem.dto.dashboard;

import java.math.BigDecimal;
import java.util.List;

public record AdminDashboardDto(
        long totalActiveStudents,
        long totalActiveInstructors,
        long openOrActiveClasses,
        long pendingPromotionApprovals,
        long pendingRefundRequests,
        long openTrialRequests,
        RevenueReportDto revenueReport,
        List<ClassOccupancyItem> classOccupancies,
        List<InstructorWorkloadItem> instructorWorkloads
) {
    public record ClassOccupancyItem(
            Long classId,
            String classCode,
            String className,
            String martialArtName,
            long activeStudents,
            int maxStudents,
            int occupancyPercent
    ) {
    }

    public record InstructorWorkloadItem(
            Long instructorProfileId,
            String instructorCode,
            String instructorName,
            long groupSessionsCount,
            long privateSessionsCount,
            BigDecimal averageRating,
            long totalReviews
    ) {
    }
}
