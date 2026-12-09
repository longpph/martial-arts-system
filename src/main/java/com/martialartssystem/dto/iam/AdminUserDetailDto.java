package com.martialartssystem.dto.iam;

import com.martialartssystem.enums.AuthProvider;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.StaffPosition;
import com.martialartssystem.enums.UserStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AdminUserDetailDto(
        Long id,
        String email,
        String fullName,
        String phone,
        String avatarUrl,
        AuthProvider authProvider,
        UserStatus status,
        List<RoleCode> roles,
        String studentCode,
        LocalDate studentJoinedDate,
        Long instructorProfileId,
        String instructorCode,
        Integer yearsOfExperience,
        BigDecimal privateHourlyRate,
        boolean acceptingPrivate,
        String instructorBio,
        String instructorPortraitUrl,
        String staffCode,
        StaffPosition staffPosition,
        String staffWorkShift,
        List<SpecialtyItemDto> specialties,
        List<CertificationItemDto> certifications,
        List<BeltItemDto> belts
) {
    public record SpecialtyItemDto(
            Long id,
            String martialArtCode,
            String martialArtName,
            boolean canTeachGroup,
            boolean canTeachPrivate,
            String qualificationNote
    ) {
    }

    public record CertificationItemDto(
            Long id,
            String martialArtName,
            String title,
            String issuingOrganization,
            String certificateCode,
            LocalDate issuedDate,
            LocalDate expiryDate
    ) {
    }

    public record BeltItemDto(
            Long id,
            String martialArtName,
            String beltName,
            String colorHex,
            LocalDate achievedDate,
            String certificateCode,
            boolean current,
            boolean removable
    ) {
    }
}
