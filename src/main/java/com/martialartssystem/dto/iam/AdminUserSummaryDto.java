package com.martialartssystem.dto.iam;

import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.UserStatus;

import java.util.List;

public record AdminUserSummaryDto(
        Long id,
        String email,
        String fullName,
        String phone,
        UserStatus status,
        List<RoleCode> roles,
        String instructorPortraitUrl
) {
}
