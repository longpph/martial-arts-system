package com.martialartssystem.dto.booking;

import java.time.LocalDate;
import java.time.LocalTime;

public record AvailableTimeSlotDto(
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        String timeRangeLabel,
        int durationMinutes
) {
}
