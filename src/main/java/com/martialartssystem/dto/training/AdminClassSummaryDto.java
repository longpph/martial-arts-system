package com.martialartssystem.dto.training;

import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.SkillLevel;

import java.time.LocalDate;
import java.util.List;

public record AdminClassSummaryDto(
        Long id,
        String classCode,
        String name,
        Long martialArtId,
        String martialArtName,
        boolean hasBeltSystem,
        Long instructorProfileId,
        String instructorName,
        Long roomId,
        String roomName,
        SkillLevel skillLevel,
        String minBeltName,
        String maxBeltName,
        long activeStudents,
        int maxStudents,
        LocalDate startDate,
        LocalDate endDate,
        MartialClassStatus status,
        List<ClassScheduleDto> schedules
) {
}
