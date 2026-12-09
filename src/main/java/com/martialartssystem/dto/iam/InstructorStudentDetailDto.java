package com.martialartssystem.dto.iam;

import com.martialartssystem.enums.Gender;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InstructorStudentDetailDto(
        Long studentProfileId,
        String studentCode,
        String fullName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        Gender gender,
        LocalDate joinedDate,
        String guardianName,
        String guardianPhone,
        BigDecimal heightCm,
        BigDecimal weightKg,
        BigDecimal bmi,
        String bmiCategory,
        String medicalNotes,
        List<String> trainingLabels,
        List<UserBeltSummaryDto> currentBelts,
        long attendedSessionsCount,
        long absentSessionsCount,
        List<RecentSessionNoteDto> recentNotes
) {

    public record RecentSessionNoteDto(
            LocalDate sessionDate,
            String sourceLabel,
            String statusLabel,
            String note
    ) {
    }
}
