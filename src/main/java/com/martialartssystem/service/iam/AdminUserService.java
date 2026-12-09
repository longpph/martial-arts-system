package com.martialartssystem.service.iam;

import com.martialartssystem.dto.iam.AdminCreateUserForm;
import com.martialartssystem.dto.iam.AdminInstructorProfileForm;
import com.martialartssystem.dto.iam.AdminUserDetailDto;
import com.martialartssystem.dto.iam.AdminUserSummaryDto;
import com.martialartssystem.dto.iam.AdminUserUpdateForm;
import com.martialartssystem.dto.iam.InstructorCertificationForm;
import com.martialartssystem.dto.iam.InstructorSpecialtyForm;
import com.martialartssystem.dto.iam.UserBeltForm;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.model.iam.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AdminUserService {

    List<AdminUserSummaryDto> findAllUsers();

    List<AdminUserSummaryDto> findAllUsers(RoleCode role);

    AdminUserDetailDto getUserDetail(Long userId);

    AdminUserUpdateForm buildUpdateForm(Long userId);

    AdminInstructorProfileForm buildInstructorProfileForm(Long userId);

    User createUser(AdminCreateUserForm form);

    User createUser(AdminCreateUserForm form, MultipartFile instructorPortrait);

    void updateUserStatus(Long targetUserId, Long actingAdminId, UserStatus status);

    void updateUserRolesAndProfiles(Long targetUserId, Long actingAdminId, AdminUserUpdateForm form);

    void updateInstructorProfile(Long targetUserId, AdminInstructorProfileForm form);

    void updateInstructorPortrait(Long targetUserId, MultipartFile portraitFile);

    void removeInstructorPortrait(Long targetUserId);

    void addSpecialty(Long userId, InstructorSpecialtyForm form);

    void removeSpecialty(Long userId, Long specialtyId);

    void addCertification(Long userId, InstructorCertificationForm form);

    void removeCertification(Long userId, Long certificationId);

    void assignBelt(Long userId, UserBeltForm form);

    void removeInstructorBelt(Long userId, Long userBeltId);
}
