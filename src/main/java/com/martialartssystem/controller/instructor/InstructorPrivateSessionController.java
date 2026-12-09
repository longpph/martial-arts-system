package com.martialartssystem.controller.instructor;

import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.booking.PrivateSessionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/instructor/private-sessions")
public class InstructorPrivateSessionController {

    private static final List<PrivateSessionStatus> ADJUSTABLE_STATUSES = List.of(
            PrivateSessionStatus.CONFIRMED,
            PrivateSessionStatus.COMPLETED,
            PrivateSessionStatus.NO_SHOW
    );

    private final PrivateSessionService privateSessionService;

    public InstructorPrivateSessionController(PrivateSessionService privateSessionService) {
        this.privateSessionService = privateSessionService;
    }

    @GetMapping
    public String listPrivateSessions(
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        model.addAttribute("privateView",
                privateSessionService.getInstructorPrivateSessionsView(principal.getId()));
        model.addAttribute("adjustableStatuses", ADJUSTABLE_STATUSES);
        return "instructor/private-sessions";
    }

    @PostMapping("/{id}/confirm")
    public String confirmSession(
            @PathVariable Long id,
            @RequestParam(required = false) Long roomId,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String message = privateSessionService.confirmPrivateSession(principal.getId(), id, roomId, false);
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/private-sessions";
    }

    @PostMapping("/{id}/reject")
    public String rejectSession(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            privateSessionService.rejectPrivateSession(principal.getId(), id, reason, false);
            redirectAttributes.addFlashAttribute("successMessage", "Đã từ chối yêu cầu kèm riêng 1-1.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/private-sessions";
    }

    @PostMapping("/{id}/complete")
    public String completeSession(
            @PathVariable Long id,
            @RequestParam(required = false) String feedback,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            privateSessionService.completePrivateSession(principal.getId(), id, feedback, false);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hoàn thành buổi kèm riêng 1-1 và lưu nhận xét.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/private-sessions";
    }

    @PostMapping("/{id}/no-show")
    public String markNoShow(
            @PathVariable Long id,
            @RequestParam(required = false) String note,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            privateSessionService.markNoShow(principal.getId(), id, note, false);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã ghi nhận học viên vắng mặt (trừ 1 buổi nếu dùng gói kèm 1-1)."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/private-sessions";
    }

    @PostMapping("/{id}/adjust-status")
    public String adjustStatusWithinWindow(
            @PathVariable Long id,
            @RequestParam PrivateSessionStatus targetStatus,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String message = privateSessionService.instructorAdjustPrivateSessionStatus(
                    principal.getId(), id, targetStatus, reason);
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/private-sessions";
    }

    @PostMapping("/{id}/cancel")
    public String cancelByInstructor(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            privateSessionService.cancelByInstructor(principal.getId(), id, reason, false);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã báo bận đột xuất cho buổi 1-1 (không trừ buổi gói của học viên)."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/private-sessions";
    }
}
