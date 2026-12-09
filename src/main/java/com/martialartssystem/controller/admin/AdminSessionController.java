package com.martialartssystem.controller.admin;

import com.martialartssystem.dto.training.AdminSessionWindowDto;
import com.martialartssystem.dto.training.ClassSessionDto;
import com.martialartssystem.dto.training.SessionAttendanceForm;
import com.martialartssystem.dto.training.SessionAttendanceViewDto;
import com.martialartssystem.enums.AttendanceStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.booking.PrivateSessionService;
import com.martialartssystem.service.catalog.MartialArtService;
import com.martialartssystem.service.training.AttendanceService;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Khu Quản trị Điểm danh & Điều chỉnh trạng thái buổi tập:
 * - Điểm danh / sửa điểm danh lớp nhóm kể cả sau 48 giờ (BR-008)
 * - Điều chỉnh an toàn trạng thái buổi Kèm riêng 1-1 (tự cân bằng buổi gói học)
 */
@Controller
@RequestMapping("/admin/sessions")
public class AdminSessionController {

    private static final List<PrivateSessionStatus> ADJUSTABLE_PRIVATE_STATUSES = List.of(
            PrivateSessionStatus.CONFIRMED,
            PrivateSessionStatus.COMPLETED,
            PrivateSessionStatus.NO_SHOW
    );

    private final AttendanceService attendanceService;
    private final MartialClassService martialClassService;
    private final MartialArtService martialArtService;
    private final PrivateSessionService privateSessionService;

    public AdminSessionController(
            AttendanceService attendanceService,
            MartialClassService martialClassService,
            MartialArtService martialArtService,
            PrivateSessionService privateSessionService
    ) {
        this.attendanceService = attendanceService;
        this.martialClassService = martialClassService;
        this.martialArtService = martialArtService;
        this.privateSessionService = privateSessionService;
    }

    @GetMapping
    public String overview(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) Long martialArtId,
            @RequestParam(required = false) PrivateSessionStatus privateStatus,
            Model model
    ) {
        LocalDate effectiveFrom = fromDate != null ? fromDate : LocalDate.now().minusDays(30);
        List<ClassSessionDto> groupSessions = martialClassService.findSessionsFromDate(effectiveFrom, martialArtId);
        Map<Long, AdminSessionWindowDto> sessionWindows =
                attendanceService.evaluateAdminAttendanceWindows(groupSessions, LocalDateTime.now());

        model.addAttribute("groupSessions", groupSessions);
        model.addAttribute("sessionWindows", sessionWindows);
        model.addAttribute("martialArts", martialArtService.findAll());
        model.addAttribute("selectedFromDate", effectiveFrom);
        model.addAttribute("selectedMartialArtId", martialArtId);

        model.addAttribute("privateSessions", privateSessionService.findAllForAdmin(privateStatus));
        model.addAttribute("privateStatuses", PrivateSessionStatus.values());
        model.addAttribute("adjustablePrivateStatuses", ADJUSTABLE_PRIVATE_STATUSES);
        model.addAttribute("selectedPrivateStatus", privateStatus);
        return "admin/sessions";
    }

    @GetMapping("/{id}/attendance")
    public String showAttendance(
            @PathVariable Long id,
            @RequestParam(required = false) String returnTo,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        SessionAttendanceViewDto view = attendanceService.getSessionAttendanceView(
                id, principal.getId(), true, LocalDateTime.now());
        String normalizedReturnTo = normalizeReturnTo(returnTo);

        model.addAttribute("attendanceView", view);
        model.addAttribute("attendanceStatuses", AttendanceStatus.values());
        model.addAttribute("returnTo", normalizedReturnTo);
        model.addAttribute("activeMenu", resolveActiveMenu(normalizedReturnTo));
        if (!model.containsAttribute("attendanceForm")) {
            model.addAttribute("attendanceForm", attendanceService.buildAttendanceForm(view));
        }
        return "admin/session-attendance";
    }

    @PostMapping("/{id}/attendance")
    public String saveAttendance(
            @PathVariable Long id,
            @RequestParam(required = false) String returnTo,
            @Valid @ModelAttribute("attendanceForm") SessionAttendanceForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        String normalizedReturnTo = normalizeReturnTo(returnTo);
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
            redirectAttributes.addAttribute("returnTo", normalizedReturnTo);
            return "redirect:/admin/sessions/" + id + "/attendance";
        }
        try {
            attendanceService.saveSessionAttendance(id, form, principal.getId(), true, LocalDateTime.now());
            redirectAttributes.addFlashAttribute("successMessage", "Quản trị viên đã cập nhật điểm danh buổi học thành công.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        redirectAttributes.addAttribute("returnTo", normalizedReturnTo);
        return "redirect:/admin/sessions/" + id + "/attendance";
    }

    @PostMapping("/private/{id}/status")
    public String adjustPrivateSessionStatus(
            @PathVariable Long id,
            @RequestParam PrivateSessionStatus targetStatus,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) Long martialArtId,
            @RequestParam(required = false) PrivateSessionStatus privateStatus,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String message = privateSessionService.adminAdjustPrivateSessionStatus(
                    principal.getId(), id, targetStatus, reason);
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        if (fromDate != null) {
            redirectAttributes.addAttribute("fromDate", fromDate.toString());
        }
        if (martialArtId != null) {
            redirectAttributes.addAttribute("martialArtId", martialArtId);
        }
        if (privateStatus != null) {
            redirectAttributes.addAttribute("privateStatus", privateStatus.name());
        }
        return "redirect:/admin/sessions";
    }

    private String normalizeReturnTo(String returnTo) {
        if ("class".equals(returnTo) || "staff-sessions".equals(returnTo)) {
            return returnTo;
        }
        return "sessions";
    }

    private String resolveActiveMenu(String returnTo) {
        return switch (returnTo) {
            case "class" -> "admin-classes";
            case "staff-sessions" -> "staff-sessions";
            default -> "admin-sessions";
        };
    }
}
