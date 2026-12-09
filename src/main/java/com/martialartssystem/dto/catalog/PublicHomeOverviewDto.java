package com.martialartssystem.dto.catalog;

import java.math.BigDecimal;
import com.martialartssystem.enums.PackageType;

public record PublicHomeOverviewDto(
        long totalMartialArts,
        long totalInstructors,
        long totalPackages,
        java.util.List<MartialArtCardDto> martialArts,
        java.util.List<PackageCardDto> packages
) {
    public record MartialArtCardDto(
            Long id,
            String code,
            String name,
            boolean hasBeltSystem,
            String description,
            String imageUrl,
            String model3dUrl
    ) {
    }

    public record PackageCardDto(
            Long id,
            String code,
            String name,
            String martialArtName,
            PackageType packageType,
            Integer durationDays,
            Integer totalSessions,
            BigDecimal price,
            String description
    ) {
    }
}
