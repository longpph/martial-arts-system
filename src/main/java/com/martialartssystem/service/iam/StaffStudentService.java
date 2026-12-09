package com.martialartssystem.service.iam;

import com.martialartssystem.dto.auth.ProfileUpdateForm;
import com.martialartssystem.dto.iam.StaffStudentSummaryDto;
import com.martialartssystem.dto.iam.UserProfileViewDto;

import java.util.List;

public interface StaffStudentService {

    List<StaffStudentSummaryDto> findStudentsForStaff(String keyword);

    UserProfileViewDto getStudentProfileForStaff(Long studentUserId);

    ProfileUpdateForm buildStudentUpdateForm(Long studentUserId);

    void updateStudentProfileByStaff(Long studentUserId, ProfileUpdateForm form, boolean actorIsAdmin);
}
