package com.martialartssystem.dto.training;

import com.martialartssystem.enums.AttendanceStatus;

import java.time.LocalDate;

public record StudentAttendanceHistoryDto(
        Long attendanceId,
        LocalDate sessionDate,
        String timeRangeLabel,
        String className,
        String martialArtName,
        AttendanceStatus status,
        String instructorNote
) {
}
