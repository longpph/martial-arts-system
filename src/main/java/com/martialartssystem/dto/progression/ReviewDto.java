package com.martialartssystem.dto.progression;

import java.time.LocalDateTime;

public record ReviewDto(
        Long id,
        String studentName,
        String studentCode,
        String targetTypeLabel,
        String targetName,
        String instructorName,
        Integer rating,
        String comment,
        boolean visible,
        LocalDateTime createdAt
) {
}
