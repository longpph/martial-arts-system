package com.martialartssystem.dto.training;

import com.martialartssystem.enums.AttendanceStatus;

import java.time.LocalDateTime;

public record AttendanceRowDto(
        Long studentProfileId,
        String studentCode,
        String studentName,
        String medicalNotes,
        AttendanceStatus currentStatus,
        LocalDateTime checkInTime,
        String instructorNote
) {
}
