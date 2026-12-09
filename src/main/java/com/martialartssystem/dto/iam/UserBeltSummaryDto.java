package com.martialartssystem.dto.iam;

import java.time.LocalDate;

public record UserBeltSummaryDto(
        String martialArtName,
        String beltName,
        String colorHex,
        LocalDate achievedDate,
        String certificateCode,
        boolean current
) {
}
