package com.martialartssystem.controller.admin;

import com.martialartssystem.dto.auth.ProfileUpdateForm;
import com.martialartssystem.dto.iam.AdminCreateUserForm;
import com.martialartssystem.dto.iam.AdminInstructorProfileForm;
import com.martialartssystem.dto.iam.AdminUserUpdateForm;
import com.martialartssystem.dto.iam.InstructorCertificationForm;
import com.martialartssystem.dto.iam.InstructorSpecialtyForm;
import com.martialartssystem.dto.iam.UserBeltForm;
import com.martialartssystem.enums.Gender;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.StaffPosition;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.catalog.BeltRankService;
import com.martialartssystem.service.catalog.MartialArtService;
import com.martialartssystem.service.iam.AdminUserService;
import com.martialartssystem.service.iam.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private static final List<RoleCode> STAFF_ASSIGNABLE_ROLES =
            List.of(RoleCode.ROLE_ADMIN, RoleCode.ROLE_STAFF);

    private final AdminUserService adminUserService;
    private final ProfileService profileService;
    private final MartialArtService martialArtService;
    private final BeltRankService beltRankService;

    public AdminUserController(
            AdminUserService adminUserService,
            ProfileService profileService,
            MartialArtService martialArtService,
            BeltRankService beltRankService
    ) {
        this.adminUserService = adminUserService;
        this.profileService = profileService;
        this.martialArtService = martialArtService;
        this.beltRankService = beltRankService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) RoleCode role, Model model) {
        model.addAttribute("users", adminUserService.findAllUsers(role));
        model.addAttribute("allRoles", RoleCode.values());
        model.addAttribute("selectedRole", role);
        model.addAttribute("staffPositions", StaffPosition.values());
        if (!model.containsAttribute("createUserForm")) {
            model.addAttribute("createUserForm", new AdminCreateUserForm());
        }
        return "admin/users";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("createUserForm") AdminCreateUserForm form,
            BindingResult bindingResult,
            @RequestParam(value = "instructorPortrait", required = false) MultipartFile instructorPortrait,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("users", adminUserService.findAllUsers());
            model.addAttribute("allRoles", RoleCode.values());
            model.addAttribute("staffPositions", StaffPosition.values());
            return "admin/users";
        }
        try {
            var created = adminUserService.createUser(form, instructorPortrait);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã tạo tài khoản '" + created.getFullName() + "' thành công.");
            return "redirect:/admin/users/" + created.getId();
        } catch (BusinessRuleException ex) {
            if ("EMAIL_EXISTS".equals(ex.getErrorCode())) {
                bindingResult.rejectValue("email", "email.exists", ex.getMessage());
            } else {
                bindingResult.reject("create.error", ex.getMessage());
            }
            model.addAttribute("users", adminUserService.findAllUsers());
            model.addAttribute("allRoles", RoleCode.values());
            model.addAttribute("staffPositions", StaffPosition.values());
            return "admin/users";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        populateDetailModel(id, model);
        if (!model.containsAttribute("personalForm")) {
            model.addAttribute("personalForm", profileService.buildUpdateForm(id));
        }
        if (!model.containsAttribute("updateForm")) {
            model.addAttribute("updateForm", adminUserService.buildUpdateForm(id));
        }
        if (!model.containsAttribute("instructorProfileForm")) {
            model.addAttribute("instructorProfileForm", adminUserService.buildInstructorProfileForm(id));
        }
        if (!model.containsAttribute("specialtyForm")) {
            model.addAttribute("specialtyForm", new InstructorSpecialtyForm());
        }
        if (!model.containsAttribute("certificationForm")) {
            model.addAttribute("certificationForm", new InstructorCertificationForm());
        }
        if (!model.containsAttribute("beltForm")) {
            model.addAttribute("beltForm", new UserBeltForm());
        }
        return "admin/user-detail";
    }

    @PostMapping("/{id}/personal-profile")
    public String updatePersonalProfile(
            @PathVariable Long id,
            @Valid @ModelAttribute("personalForm") ProfileUpdateForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            String firstError = bindingResult.getAllErrors().get(0).getDefaultMessage();
            redirectAttributes.addFlashAttribute("errorMessage",
                    firstError != null && !firstError.isBlank()
                            ? firstError
                            : "Thông tin cá nhân / hồ sơ học viên không hợp lệ.");
            return "redirect:/admin/users/" + id;
        }
        try {
            profileService.updateProfile(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật thông tin cá nhân và hồ sơ học viên.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/status")
    public String updateUserStatus(
            @PathVariable Long id,
            @RequestParam UserStatus status,
            @AuthenticationPrincipal CustomUserDetails currentAdmin,
            RedirectAttributes redirectAttributes
    ) {
        try {
            adminUserService.updateUserStatus(id, currentAdmin.getId(), status);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã cập nhật trạng thái tài khoản thành '" + status.getDisplayName() + "'."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/roles-profiles")
    public String updateRolesAndProfiles(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentAdmin,
            @Valid @ModelAttribute("updateForm") AdminUserUpdateForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Vui lòng chọn ít nhất 1 vai trò và kiểm tra dữ liệu hồ sơ hợp lệ.");
            return "redirect:/admin/users/" + id;
        }
        try {
            adminUserService.updateUserRolesAndProfiles(id, currentAdmin.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật vai trò và hồ sơ nhân sự.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/instructor-profile")
    public String updateInstructorProfile(
            @PathVariable Long id,
            @Valid @ModelAttribute("instructorProfileForm") AdminInstructorProfileForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Hồ sơ Huấn luyện viên không hợp lệ. Vui lòng kiểm tra số năm kinh nghiệm, giá kèm 1-1 và độ dài tiểu sử.");
            return "redirect:/admin/users/" + id;
        }
        try {
            adminUserService.updateInstructorProfile(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật hồ sơ & tiểu sử Huấn luyện viên.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/instructor-portrait")
    public String updateInstructorPortrait(
            @PathVariable Long id,
            @RequestParam("portraitFile") MultipartFile portraitFile,
            RedirectAttributes redirectAttributes
    ) {
        try {
            adminUserService.updateInstructorPortrait(id, portraitFile);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã cập nhật ảnh chân dung công khai của Huấn luyện viên.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/instructor-portrait/delete")
    public String removeInstructorPortrait(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            adminUserService.removeInstructorPortrait(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã gỡ ảnh chân dung công khai của Huấn luyện viên.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/specialties")
    public String addSpecialty(
            @PathVariable Long id,
            @Valid @ModelAttribute("specialtyForm") InstructorSpecialtyForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng chọn bộ môn chuyên môn hợp lệ.");
            return "redirect:/admin/users/" + id;
        }
        try {
            adminUserService.addSpecialty(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm chuyên môn giảng dạy cho HLV.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/specialties/{specialtyId}/delete")
    public String removeSpecialty(
            @PathVariable Long id,
            @PathVariable Long specialtyId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            adminUserService.removeSpecialty(id, specialtyId);
            redirectAttributes.addFlashAttribute("successMessage", "Đã gỡ chuyên môn giảng dạy.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/certifications")
    public String addCertification(
            @PathVariable Long id,
            @Valid @ModelAttribute("certificationForm") InstructorCertificationForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng nhập đầy đủ tên chứng chỉ và đơn vị cấp.");
            return "redirect:/admin/users/" + id;
        }
        try {
            adminUserService.addCertification(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm chứng chỉ chuyên môn cho HLV.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/certifications/{certId}/delete")
    public String removeCertification(
            @PathVariable Long id,
            @PathVariable Long certId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            adminUserService.removeCertification(id, certId);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa chứng chỉ chuyên môn.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/belts")
    public String assignBelt(
            @PathVariable Long id,
            @Valid @ModelAttribute("beltForm") UserBeltForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng chọn cấp đai và ngày đạt đai hợp lệ.");
            return "redirect:/admin/users/" + id;
        }
        try {
            adminUserService.assignBelt(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã ghi nhận cấp đai mới vào hồ sơ.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/belts/{beltId}/delete")
    public String removeInstructorBelt(
            @PathVariable Long id,
            @PathVariable Long beltId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            adminUserService.removeInstructorBelt(id, beltId);
            redirectAttributes.addFlashAttribute("successMessage", "Đã gỡ bản ghi cấp đai của Huấn luyện viên.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    private void populateDetailModel(Long userId, Model model) {
        var detail = adminUserService.getUserDetail(userId);
        boolean isStaffAccount = detail.roles().contains(RoleCode.ROLE_STAFF)
                || detail.roles().contains(RoleCode.ROLE_ADMIN);

        model.addAttribute("userDetail", detail);
        model.addAttribute("isStaffAccount", isStaffAccount);
        model.addAttribute("staffAssignableRoles", STAFF_ASSIGNABLE_ROLES);
        model.addAttribute("userStatuses", UserStatus.values());
        model.addAttribute("genders", Gender.values());
        model.addAttribute("staffPositions", StaffPosition.values());
        model.addAttribute("martialArts", martialArtService.findAll());
        model.addAttribute("beltRanks", beltRankService.findAll(null));
    }
}
