package com.martialartssystem.dto.catalog;

import java.util.List;

public record PublicMartialArtDetailDto(
        Long id,
        String code,
        String name,
        boolean hasBeltSystem,
        String description,
        String imageUrl,
        String model3dUrl,
        List<BeltRankItemDto> beltRanks,
        List<PublicInstructorCardDto> instructors,
        List<TrainingPhotoDto> trainingPhotos
) {
    public record BeltRankItemDto(
            Long id,
            String name,
            String colorHex,
            int levelOrder,
            int minSessionsRequired,
            int minMonthsRequired,
            String description
    ) {
    }

    public record TrainingPhotoDto(
            String imageUrl,
            String title,
            String caption
    ) {
    }
}
