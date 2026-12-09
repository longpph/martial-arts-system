package com.martialartssystem.dto.progression;

public record PromotionSessionOptionDto(
        String sessionKey,
        Long sessionId,
        boolean privateSession,
        Long martialArtId,
        Long studentProfileId,
        String label
) {
}
