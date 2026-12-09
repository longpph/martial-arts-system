package com.martialartssystem.dto.progression;

import java.math.BigDecimal;

public record RatingSummaryDto(
        BigDecimal averageRating,
        long totalReviews
) {
}
