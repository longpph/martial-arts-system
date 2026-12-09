package com.martialartssystem.dto.training;

import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.SkillLevel;

import java.time.LocalDate;
import java.util.List;

public record PublicClassDetailDto(
        Long id,
        String classCode,
        String name,
        Long martialArtId,
        String martialArtName,
        boolean hasBeltSystem,
        Long instructorProfileId,
        String instructorName,
        int instructorYearsOfExperience,
        String roomName,
        String roomTypeDisplayName,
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
        String description,
        List<ClassScheduleDto> schedules,
        List<ClassSessionDto> upcomingSessions
) {
}
