package com.martialartssystem.dto.iam;

import java.math.BigDecimal;
import java.util.List;

public record InstructorStudentSummaryDto(
        Long studentProfileId,
        String studentCode,
        String fullName,
        String phone,
        List<String> trainingLabels,
        List<UserBeltSummaryDto> currentBelts,
        BigDecimal heightCm,
        BigDecimal weightKg,
        BigDecimal bmi,
        String bmiCategory,
        String medicalNotes,
        boolean hasMedicalAlert
) {
}
