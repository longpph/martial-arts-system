package com.martialartssystem.controller.staff;

import com.martialartssystem.dto.auth.ProfileUpdateForm;
import com.martialartssystem.enums.Gender;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.iam.StaffStudentService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Hoàn thiện ADR-015: Lễ tân (STAFF) xem danh sách và cập nhật thông tin định danh / hồ sơ võ sinh
 * thay cho Học viên thuần (Read-Only tại /profile).
 */
@Controller
@RequestMapping("/staff/students")
public class StaffStudentController {

    private final StaffStudentService staffStudentService;

    public StaffStudentController(StaffStudentService staffStudentService) {
        this.staffStudentService = staffStudentService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("students", staffStudentService.findStudentsForStaff(keyword));
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        return "staff/students";
    }

    @GetMapping("/{userId}")
    public String detail(@PathVariable Long userId, Model model) {
        model.addAttribute("studentView", staffStudentService.getStudentProfileForStaff(userId));
        if (!model.containsAttribute("studentProfileForm")) {
            model.addAttribute("studentProfileForm", staffStudentService.buildStudentUpdateForm(userId));
        }
        model.addAttribute("genders", Gender.values());
        return "staff/student-detail";
    }

    @PostMapping("/{userId}/profile")
    public String updateStudentProfile(
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @ModelAttribute("studentProfileForm") ProfileUpdateForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("studentView", staffStudentService.getStudentProfileForStaff(userId));
            model.addAttribute("genders", Gender.values());
            return "staff/student-detail";
        }
        try {
            boolean actorIsAdmin = currentUser != null && currentUser.hasRole(RoleCode.ROLE_ADMIN);
            staffStudentService.updateStudentProfileByStaff(userId, form, actorIsAdmin);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật hồ sơ Học viên thành công.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/staff/students/" + userId;
    }
}
