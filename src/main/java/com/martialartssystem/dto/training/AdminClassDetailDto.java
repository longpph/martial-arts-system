package com.martialartssystem.dto.training;

import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.SkillLevel;

import java.time.LocalDate;
import java.util.List;

public record AdminClassDetailDto(
        Long id,
        String classCode,
        String name,
        Long martialArtId,
        String martialArtName,
        boolean hasBeltSystem,
        Long instructorProfileId,
        String instructorName,
        String instructorCode,
        Long roomId,
        String roomName,
        int roomMaxCapacity,
        SkillLevel skillLevel,
        String minBeltName,
        String minBeltColorHex,
        String maxBeltName,
        String maxBeltColorHex,
        long activeStudents,
        int maxStudents,
        LocalDate startDate,
        LocalDate endDate,
        MartialClassStatus status,
        String description,
        List<MartialClassStatus> allowedNextStatuses,
        List<ClassScheduleDto> schedules,
        List<ClassSessionDto> sessions
) {
}
