package com.martialartssystem.dto.finance;

import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.PackageType;

import java.time.LocalDate;

public record EnrollmentSummaryDto(
        Long id,
        Long studentProfileId,
        String studentCode,
        String studentName,
        Long tuitionPackageId,
        String packageName,
        PackageType packageType,
        Long martialClassId,
        String classCode,
        String className,
        String martialArtName,
        String preferredInstructorName,
        LocalDate startDate,
        LocalDate endDate,
        Integer totalSessions,
        Integer remainingSessions,
        EnrollmentStatus status,
        LocalDate pauseStartDate,
        LocalDate pauseEndDate,
        int pauseCount,
        Long invoiceId
) {
}
