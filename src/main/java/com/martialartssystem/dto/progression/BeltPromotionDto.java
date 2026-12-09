package com.martialartssystem.dto.progression;

import com.martialartssystem.enums.BeltPromotionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BeltPromotionDto(
        Long id,
        Long studentProfileId,
        String studentCode,
        String studentName,
        Long martialArtId,
        String martialArtName,
        Long currentBeltId,
        String currentBeltName,
        String currentBeltColorHex,
        Long targetBeltId,
        String targetBeltName,
        String targetBeltColorHex,
        Long classSessionId,
        Long privateSessionId,
        String sessionSummary,
        boolean gradeAllowed,
        Long nominatedByInstructorId,
        String nominatedByInstructorName,
        BeltPromotionStatus status,
        BigDecimal techniqueScore,
        BigDecimal sparringScore,
        BigDecimal theoryScore,
        BigDecimal averageScore,
        String examinerComment,
        String approvedByAdminName,
        LocalDateTime approvedAt,
        String adminNote,
        LocalDateTime createdAt
) {
}
