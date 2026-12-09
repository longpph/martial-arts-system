package com.martialartssystem.dto.iam;

import com.martialartssystem.enums.UserStatus;

import java.time.LocalDate;

public record StaffStudentSummaryDto(
        Long userId,
        String studentCode,
        String fullName,
        String email,
        String phone,
        LocalDate joinedDate,
        UserStatus status,
        String guardianName,
        String guardianPhone
) {
}
