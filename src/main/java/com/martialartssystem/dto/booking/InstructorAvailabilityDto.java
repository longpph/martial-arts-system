package com.martialartssystem.dto.booking;

import java.time.LocalDate;
import java.time.LocalTime;

public record InstructorAvailabilityDto(
        Long id,
        boolean recurring,
        Integer dayOfWeek,
        String dayOfWeekLabel,
        LocalDate specificDate,
        LocalTime startTime,
        LocalTime endTime,
        String timeRangeLabel,
        boolean active
) {
}
