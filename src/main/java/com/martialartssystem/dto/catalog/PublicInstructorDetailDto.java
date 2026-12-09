package com.martialartssystem.dto.catalog;

import com.martialartssystem.dto.iam.AdminUserDetailDto;
import com.martialartssystem.dto.iam.UserBeltSummaryDto;

import java.math.BigDecimal;
import java.util.List;

public record PublicInstructorDetailDto(
        Long instructorProfileId,
        String instructorCode,
        String fullName,
        int yearsOfExperience,
        BigDecimal privateHourlyRate,
        boolean acceptingPrivate,
        String bio,
        String portraitUrl,
        List<AdminUserDetailDto.SpecialtyItemDto> specialties,
        List<AdminUserDetailDto.CertificationItemDto> certifications,
        List<UserBeltSummaryDto> currentBelts
) {
}
