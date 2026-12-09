package com.martialartssystem.dto.catalog;

import com.martialartssystem.dto.iam.UserBeltSummaryDto;

import java.math.BigDecimal;
import java.util.List;

public record PublicInstructorCardDto(
        Long instructorProfileId,
        String instructorCode,
        String fullName,
        int yearsOfExperience,
        BigDecimal privateHourlyRate,
        boolean acceptingPrivate,
        String bio,
        String portraitUrl,
        List<String> specialtyNames,
        List<UserBeltSummaryDto> currentBelts
) {
}
