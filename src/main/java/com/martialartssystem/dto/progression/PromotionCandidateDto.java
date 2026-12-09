package com.martialartssystem.dto.progression;

import java.time.LocalDate;

public record PromotionCandidateDto(
        Long studentProfileId,
        String studentCode,
        String studentName,
        Long martialArtId,
        String martialArtName,
        Long currentBeltId,
        String currentBeltName,
        String currentBeltColorHex,
        LocalDate achievedDate,
        Long nextBeltId,
        String nextBeltName,
        String nextBeltColorHex,
        long attendedSessions,
        int minSessionsRequired,
        long monthsElapsed,
        int minMonthsRequired,
        boolean hasOverdueInvoice,
        boolean hasOpenPromotion,
        boolean eligible,
        String eligibilityNote
) {
}
