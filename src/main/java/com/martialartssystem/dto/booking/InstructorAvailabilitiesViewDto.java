package com.martialartssystem.dto.booking;

import java.math.BigDecimal;
import java.util.List;

public record InstructorAvailabilitiesViewDto(
        String instructorName,
        String instructorCode,
        boolean acceptingPrivate,
        BigDecimal privateHourlyRate,
        List<InstructorAvailabilityDto> availabilities
) {
}
