package com.martialartssystem.dto.booking;

import java.time.LocalDate;

public record PrivatePackageOptionDto(
        Long enrollmentId,
        String packageName,
        Long martialArtId,
        String martialArtName,
        Integer remainingSessions,
        Integer totalSessions,
        LocalDate endDate,
        Long preferredInstructorId
) {
}
