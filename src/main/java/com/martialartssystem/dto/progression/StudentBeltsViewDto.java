package com.martialartssystem.dto.progression;

import com.martialartssystem.dto.iam.UserBeltSummaryDto;

import java.time.LocalDate;
import java.util.List;

public record StudentBeltsViewDto(
        List<BeltProgressItemDto> currentBeltsProgress,
        List<UserBeltSummaryDto> beltHistory,
        List<BeltPromotionDto> promotions
) {
    public record BeltProgressItemDto(
            Long martialArtId,
            String martialArtName,
            String currentBeltName,
            String currentBeltColorHex,
            int currentLevelOrder,
            LocalDate achievedDate,
            String certificateCode,
            String nextBeltName,
            String nextBeltColorHex,
            long attendedSessionsSinceBelt,
            int minSessionsRequired,
            long monthsSinceBelt,
            int minMonthsRequired
    ) {
    }
}
