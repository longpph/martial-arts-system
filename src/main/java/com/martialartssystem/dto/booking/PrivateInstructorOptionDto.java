package com.martialartssystem.dto.booking;

import java.math.BigDecimal;
import java.util.List;

public record PrivateInstructorOptionDto(
        Long instructorProfileId,
        String instructorCode,
        String fullName,
        BigDecimal privateHourlyRate,
        int yearsOfExperience,
        List<PrivateSpecialtyOptionDto> privateSpecialties
) {
}
