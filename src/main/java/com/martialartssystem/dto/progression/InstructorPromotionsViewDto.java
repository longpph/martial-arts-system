package com.martialartssystem.dto.progression;

import java.util.List;

public record InstructorPromotionsViewDto(
        List<PromotionCandidateDto> candidates,
        List<BeltPromotionDto> promotions,
        List<PromotionSessionOptionDto> availableSessions
) {
}
