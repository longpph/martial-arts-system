package com.martialartssystem.dto.progression;

import java.util.List;

public record StudentReviewsViewDto(
        List<EligibleTargetDto> eligibleTargets,
        List<ReviewDto> myReviews
) {
    public record EligibleTargetDto(
            Long martialClassId,
            Long privateSessionId,
            String targetTypeLabel,
            String targetName,
            String instructorName,
            String qualificationNote
    ) {
    }
}
