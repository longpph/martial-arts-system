package com.martialartssystem.dto.training;

import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.SkillLevel;

import java.time.LocalDate;
import java.util.List;

public record PublicClassCardDto(
        Long id,
        String classCode,
        String name,
        Long martialArtId,
        String martialArtName,
        boolean hasBeltSystem,
        Long instructorProfileId,
        String instructorName,
        String roomName,
        SkillLevel skillLevel,
        String minBeltName,
        String minBeltColorHex,
        String maxBeltName,
        String maxBeltColorHex,
        long activeStudents,
        int maxStudents,
        long availableSlots,
        LocalDate startDate,
        LocalDate endDate,
        MartialClassStatus status,
        List<ClassScheduleDto> schedules
) {
}
