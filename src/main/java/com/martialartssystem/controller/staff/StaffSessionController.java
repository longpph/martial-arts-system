package com.martialartssystem.controller.staff;

import com.martialartssystem.dto.training.ClassSessionDto;
import com.martialartssystem.dto.training.InstructorOptionDto;
import com.martialartssystem.dto.training.SubstituteInstructorForm;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.catalog.MartialArtService;
import com.martialartssystem.service.training.MartialClassService;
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
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/staff/sessions")
public class StaffSessionController {

    private final MartialClassService martialClassService;
    private final MartialArtService martialArtService;

    public StaffSessionController(
            MartialClassService martialClassService,
            MartialArtService martialArtService
    ) {
        this.martialClassService = martialClassService;
        this.martialArtService = martialArtService;
    }

    @GetMapping
    public String listSessions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) Long martialArtId,
            Model model
    ) {
        LocalDate effectiveDate = fromDate != null ? fromDate : LocalDate.now();
        List<ClassSessionDto> sessions = martialClassService.findSessionsFromDate(effectiveDate, martialArtId);
        Map<Long, List<InstructorOptionDto>> instructorsByMartialArt =
                martialClassService.findEligibleGroupInstructorsMap(
                        sessions.stream().map(ClassSessionDto::martialArtId).toList());

        model.addAttribute("sessions", sessions);
        model.addAttribute("martialArts", martialArtService.findAll());
        model.addAttribute("selectedFromDate", effectiveDate);
        model.addAttribute("selectedMartialArtId", martialArtId);
        model.addAttribute("instructorsByMartialArt", instructorsByMartialArt);
        return "staff/sessions";
    }

    @PostMapping("/{id}/substitute")
    public String assignSubstitute(
            @PathVariable Long id,
            @Valid @ModelAttribute SubstituteInstructorForm form,
            BindingResult bindingResult,
            @RequestParam(required = false) Long redirectClassId,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
            return resolveRedirect(redirectClassId, principal);
        }
        try {
            martialClassService.assignSubstituteInstructor(id, form);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã gán Huấn luyện viên dạy thay thành công (đã kiểm tra chuyên môn & chống trùng lịch)."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return resolveRedirect(redirectClassId, principal);
    }

    private String resolveRedirect(Long redirectClassId, CustomUserDetails principal) {
        if (redirectClassId != null && principal != null && principal.hasRole(RoleCode.ROLE_ADMIN)) {
            return "redirect:/admin/classes/" + redirectClassId;
        }
        return "redirect:/staff/sessions";
    }
}
