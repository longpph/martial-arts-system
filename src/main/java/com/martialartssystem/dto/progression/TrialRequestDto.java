package com.martialartssystem.dto.progression;

import com.martialartssystem.enums.TrialRequestStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TrialRequestDto(
        Long id,
        String fullName,
        String phone,
        String email,
        Long martialArtId,
        String martialArtName,
        Long scheduledSessionId,
        String scheduledClassName,
        LocalDate scheduledSessionDate,
        String scheduledTimeRange,
        String preferredScheduleNote,
        TrialRequestStatus status,
        String assignedStaffName,
        String note,
        LocalDateTime createdAt
) {
}
