package com.martialartssystem.dto.training;

import com.martialartssystem.enums.ClassSessionStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public record ClassSessionDto(
        Long id,
        Long martialClassId,
        String classCode,
        String className,
        Long martialArtId,
        String martialArtName,
        Long instructorProfileId,
        String instructorName,
        boolean substituteInstructor,
        Long roomId,
        String roomName,
        LocalDate sessionDate,
        String dayOfWeekLabel,
        LocalTime startTime,
        LocalTime endTime,
        String timeRangeLabel,
        String topic,
        ClassSessionStatus status,
        String notes
) {
}
