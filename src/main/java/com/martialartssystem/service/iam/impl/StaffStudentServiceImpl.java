package com.martialartssystem.service.iam.impl;

import com.martialartssystem.dto.auth.ProfileUpdateForm;
import com.martialartssystem.dto.iam.StaffStudentSummaryDto;
import com.martialartssystem.dto.iam.UserProfileViewDto;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.service.iam.ProfileService;
import com.martialartssystem.service.iam.StaffStudentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class StaffStudentServiceImpl implements StaffStudentService {

    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService;

    public StaffStudentServiceImpl(
            StudentProfileRepository studentProfileRepository,
            UserRepository userRepository,
            ProfileService profileService
    ) {
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
        this.profileService = profileService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffStudentSummaryDto> findStudentsForStaff(String keyword) {
        String normalized = keyword != null ? keyword.trim().toLowerCase(Locale.ROOT) : "";
        return studentProfileRepository.findAllWithUser().stream()
                .filter(sp -> matchesKeyword(sp, normalized))
                .map(sp -> new StaffStudentSummaryDto(
                        sp.getUser().getId(),
                        sp.getStudentCode(),
                        sp.getUser().getFullName(),
                        sp.getUser().getEmail(),
                        sp.getUser().getPhone(),
                        sp.getJoinedDate(),
                        sp.getUser().getStatus(),
                        sp.getGuardianName(),
                        sp.getGuardianPhone()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileViewDto getStudentProfileForStaff(Long studentUserId) {
        requireStudentProfile(studentUserId);
        return profileService.getProfileView(studentUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileUpdateForm buildStudentUpdateForm(Long studentUserId) {
        requireStudentProfile(studentUserId);
        ProfileUpdateForm form = profileService.buildUpdateForm(studentUserId);
        form.setInstructorBio(null);
        return form;
    }

    @Override
    @Transactional
    public void updateStudentProfileByStaff(Long studentUserId, ProfileUpdateForm form, boolean actorIsAdmin) {
        requireStudentProfile(studentUserId);
        User targetUser = userRepository.findByIdWithRoles(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản Học viên", studentUserId));

        // Bảo vệ phân quyền: Lễ tân thuần không được sửa hồ sơ tài khoản có vai trò Quản trị hoặc Nhân viên
        if (!actorIsAdmin) {
            boolean isPrivilegedAccount = targetUser.getUserRoles().stream()
                    .map(ur -> ur.getRole().getCode())
                    .anyMatch(code -> code == RoleCode.ROLE_ADMIN || code == RoleCode.ROLE_STAFF);
            if (isPrivilegedAccount) {
                throw new BusinessRuleException(
                        "STAFF_CANNOT_EDIT_PRIVILEGED",
                        "Lễ tân không có quyền chỉnh sửa hồ sơ tài khoản thuộc nhóm Quản trị / Nhân sự."
                );
            }
        }

        // Đảm bảo form Lễ tân không bao giờ ghi đè tiểu sử HLV
        form.setInstructorBio(null);
        profileService.updateProfile(studentUserId, form);
    }

    private StudentProfile requireStudentProfile(Long studentUserId) {
        return studentProfileRepository.findByUserIdWithUser(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Hồ sơ Học viên", studentUserId));
    }

    private boolean matchesKeyword(StudentProfile sp, String normalized) {
        if (normalized.isEmpty()) {
            return true;
        }
        User u = sp.getUser();
        return containsIgnoreCase(sp.getStudentCode(), normalized)
                || containsIgnoreCase(u.getFullName(), normalized)
                || containsIgnoreCase(u.getEmail(), normalized)
                || containsIgnoreCase(u.getPhone(), normalized);
    }

    private boolean containsIgnoreCase(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }
}
