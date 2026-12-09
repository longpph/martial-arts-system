package com.martialartssystem.controller.instructor;

import com.martialartssystem.dto.iam.InstructorStudentHealthForm;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.iam.InstructorStudentService;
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
 * Cổng Huấn luyện viên: xem danh sách học viên thuộc lớp / kèm 1-1 mình phụ trách
 * và cập nhật trực tiếp 3 chỉ số thể trạng (chiều cao, cân nặng, ghi chú sức khỏe).
 */
@Controller
@RequestMapping("/instructor/students")
public class InstructorStudentController {

    private final InstructorStudentService instructorStudentService;

    public InstructorStudentController(InstructorStudentService instructorStudentService) {
        this.instructorStudentService = instructorStudentService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) String keyword,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        model.addAttribute("classes", instructorStudentService.findInstructorClasses(principal.getId()));
        model.addAttribute("students", instructorStudentService.findManagedStudents(principal.getId(), classId, keyword));
        model.addAttribute("selectedClassId", classId);
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        return "instructor/students";
    }

    @GetMapping("/{studentProfileId}")
    public String detail(
            @PathVariable Long studentProfileId,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        model.addAttribute("student",
                instructorStudentService.getStudentDetailForInstructor(principal.getId(), studentProfileId));
        if (!model.containsAttribute("healthForm")) {
            model.addAttribute("healthForm",
                    instructorStudentService.buildHealthForm(principal.getId(), studentProfileId));
        }
        return "instructor/student-detail";
    }

    @PostMapping("/{studentProfileId}/health")
    public String updateHealthMetrics(
            @PathVariable Long studentProfileId,
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @ModelAttribute("healthForm") InstructorStudentHealthForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("student",
                    instructorStudentService.getStudentDetailForInstructor(principal.getId(), studentProfileId));
            return "instructor/student-detail";
        }
        try {
            instructorStudentService.updateStudentHealthMetrics(principal.getId(), studentProfileId, form);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã cập nhật chỉ số thể trạng và ghi chú sức khỏe cho học viên."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/students/" + studentProfileId;
    }
}
