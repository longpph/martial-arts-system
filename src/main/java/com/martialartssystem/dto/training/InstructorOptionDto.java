package com.martialartssystem.dto.training;

import java.util.List;
import java.util.stream.Collectors;

public record InstructorOptionDto(
        Long instructorProfileId,
        String instructorCode,
        String fullName,
        List<Long> groupMartialArtIds,
        String specialtySummary
) {
    public String groupMartialArtIdsCsv() {
        if (groupMartialArtIds == null || groupMartialArtIds.isEmpty()) {
            return "";
        }
        return groupMartialArtIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }
}
