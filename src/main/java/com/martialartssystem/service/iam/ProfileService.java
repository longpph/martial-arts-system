package com.martialartssystem.service.iam;

import com.martialartssystem.dto.auth.ChangePasswordForm;
import com.martialartssystem.dto.auth.ProfileUpdateForm;
import com.martialartssystem.dto.iam.UserProfileViewDto;
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {

    UserProfileViewDto getProfileView(Long userId);

    ProfileUpdateForm buildUpdateForm(Long userId);

    void updateProfile(Long userId, ProfileUpdateForm form);

    void updateAvatar(Long userId, MultipartFile avatarFile);

    void removeAvatar(Long userId);

    void changePassword(Long userId, ChangePasswordForm form);
}
