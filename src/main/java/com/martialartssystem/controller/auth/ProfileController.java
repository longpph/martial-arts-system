package com.martialartssystem.controller.auth;

import com.martialartssystem.dto.auth.ChangePasswordForm;
import com.martialartssystem.dto.auth.ProfileUpdateForm;
import com.martialartssystem.enums.Gender;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.iam.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public String profilePage(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        populateCommonProfileModel(currentUser, model);
        if (canSelfEditProfile(currentUser) && !model.containsAttribute("profileForm")) {
            model.addAttribute("profileForm", profileService.buildUpdateForm(currentUser.getId()));
        }
        if (!model.containsAttribute("passwordForm")) {
            model.addAttribute("passwordForm", new ChangePasswordForm());
        }
        return "auth/profile";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'INSTRUCTOR')")
    public String updateProfile(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @ModelAttribute("profileForm") ProfileUpdateForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateCommonProfileModel(currentUser, model);
            model.addAttribute("passwordForm", new ChangePasswordForm());
            return "auth/profile";
        }
        try {
            profileService.updateProfile(currentUser.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật hồ sơ cá nhân thành công.");
            return "redirect:/profile";
        } catch (BusinessRuleException ex) {
            bindingResult.reject("profile.error", ex.getMessage());
            populateCommonProfileModel(currentUser, model);
            model.addAttribute("passwordForm", new ChangePasswordForm());
            return "auth/profile";
        }
    }

    @PostMapping("/avatar")
    public String updateAvatar(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam("avatarFile") MultipartFile avatarFile,
            RedirectAttributes redirectAttributes
    ) {
        try {
            profileService.updateAvatar(currentUser.getId(), avatarFile);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật ảnh đại diện cá nhân.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @ModelAttribute("passwordForm") ChangePasswordForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateCommonProfileModel(currentUser, model);
            if (canSelfEditProfile(currentUser)) {
                model.addAttribute("profileForm", profileService.buildUpdateForm(currentUser.getId()));
            }
            return "auth/profile";
        }
        try {
            profileService.changePassword(currentUser.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công.");
            return "redirect:/profile";
        } catch (BusinessRuleException ex) {
            if ("CURRENT_PASSWORD_INVALID".equals(ex.getErrorCode())) {
                bindingResult.rejectValue("currentPassword", "password.invalid", ex.getMessage());
            } else if ("PASSWORD_MISMATCH".equals(ex.getErrorCode())) {
                bindingResult.rejectValue("confirmPassword", "password.mismatch", ex.getMessage());
            } else {
                bindingResult.reject("password.error", ex.getMessage());
            }
            populateCommonProfileModel(currentUser, model);
            if (canSelfEditProfile(currentUser)) {
                model.addAttribute("profileForm", profileService.buildUpdateForm(currentUser.getId()));
            }
            return "auth/profile";
        }
    }

    private void populateCommonProfileModel(CustomUserDetails currentUser, Model model) {
        model.addAttribute("profileView", profileService.getProfileView(currentUser.getId()));
        model.addAttribute("canEditProfile", canSelfEditProfile(currentUser));
        model.addAttribute("genders", Gender.values());
    }

    private boolean canSelfEditProfile(CustomUserDetails currentUser) {
        return currentUser.hasRole(RoleCode.ROLE_ADMIN)
                || currentUser.hasRole(RoleCode.ROLE_STAFF)
                || currentUser.hasRole(RoleCode.ROLE_INSTRUCTOR);
    }
}
