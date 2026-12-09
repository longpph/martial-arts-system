package com.martialartssystem.dto.iam;

import com.martialartssystem.enums.AuthProvider;
import com.martialartssystem.enums.Gender;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.StaffPosition;
import com.martialartssystem.enums.UserStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * View DTO đầy đủ cho trang Hồ sơ cá nhân (/profile), nạp sẵn trong Service để tuân thủ open-in-view=false.
 */
public record UserProfileViewDto(
        Long userId,
        String email,
        String fullName,
        String phone,
        String avatarUrl,
        LocalDate dateOfBirth,
        Gender gender,
        String address,
        AuthProvider authProvider,
        UserStatus status,
        List<RoleCode> roles,
        boolean hasStudentProfile,
        String studentCode,
        LocalDate studentJoinedDate,
        BigDecimal studentHeightCm,
        BigDecimal studentWeightKg,
        String studentMedicalNotes,
        String studentGuardianName,
        String studentGuardianPhone,
        boolean hasInstructorProfile,
        String instructorCode,
        Integer instructorYearsOfExperience,
        BigDecimal instructorHourlyRate,
        boolean hasStaffProfile,
        String staffCode,
        StaffPosition staffPosition,
        String staffWorkShift,
        List<UserBeltSummaryDto> currentBelts
) {
}
