package com.martialartssystem.controller.instructor;

import com.martialartssystem.dto.training.SessionAttendanceForm;
import com.martialartssystem.dto.training.SessionAttendanceViewDto;
import com.martialartssystem.enums.AttendanceStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.training.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/instructor/sessions")
public class InstructorAttendanceController {

    private final AttendanceService attendanceService;

    public InstructorAttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public String mySessions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        LocalDate effectiveDate = fromDate != null ? fromDate : LocalDate.now().minusMonths(3);
        model.addAttribute("sessions", attendanceService.findInstructorSessions(principal.getId(), effectiveDate));
        model.addAttribute("selectedFromDate", fromDate != null ? fromDate : LocalDate.now());
        return "instructor/sessions";
    }

    @GetMapping("/{id}/attendance")
    public String showAttendance(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        // Trong Cổng HLV (/instructor/**), luôn áp dụng quy tắc điểm danh 48h (BR-008);
        // quyền chỉnh sửa quá 48h của Quản trị viên tách riêng tại /admin/sessions/{id}/attendance.
        SessionAttendanceViewDto view = attendanceService.getSessionAttendanceView(
                id, principal.getId(), false, LocalDateTime.now());

        model.addAttribute("attendanceView", view);
        model.addAttribute("attendanceStatuses", AttendanceStatus.values());
        if (!model.containsAttribute("attendanceForm")) {
            model.addAttribute("attendanceForm", attendanceService.buildAttendanceForm(view));
        }
        return "instructor/attendance";
    }

    @PostMapping("/{id}/attendance")
    public String saveAttendance(
            @PathVariable Long id,
            @Valid @ModelAttribute("attendanceForm") SessionAttendanceForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
            return "redirect:/instructor/sessions/" + id + "/attendance";
        }
        try {
            attendanceService.saveSessionAttendance(id, form, principal.getId(), false, LocalDateTime.now());
            redirectAttributes.addFlashAttribute("successMessage", "Đã lưu điểm danh & nhận xét buổi học thành công.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/sessions/" + id + "/attendance";
    }
}
