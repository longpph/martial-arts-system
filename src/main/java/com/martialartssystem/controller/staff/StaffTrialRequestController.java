package com.martialartssystem.controller.staff;

import com.martialartssystem.enums.TrialRequestStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.progression.TrialRequestService;
import com.martialartssystem.service.training.MartialClassService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/staff/trial-requests")
public class StaffTrialRequestController {

    private final TrialRequestService trialRequestService;
    private final MartialClassService martialClassService;

    public StaffTrialRequestController(
            TrialRequestService trialRequestService,
            MartialClassService martialClassService
    ) {
        this.trialRequestService = trialRequestService;
        this.martialClassService = martialClassService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) TrialRequestStatus status, Model model) {
        model.addAttribute("requests", trialRequestService.findAll(status));
        model.addAttribute("statuses", TrialRequestStatus.values());
        model.addAttribute("selectedStatus", status);

        model.addAttribute("sessionsByMartialArt",
                martialClassService.findUpcomingTrialSessionsByMartialArt(LocalDateTime.now()));
        return "staff/trial-requests";
    }

    @PostMapping("/{id}/contact")
    public String markContacted(
            @PathVariable Long id,
            @RequestParam(required = false) String note,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            trialRequestService.markContacted(id, principal.getId(), note);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái: Đã liên hệ tư vấn.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/staff/trial-requests";
    }

    @PostMapping("/{id}/schedule")
    public String schedule(
            @PathVariable Long id,
            @RequestParam Long classSessionId,
            @RequestParam(required = false) String note,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            trialRequestService.scheduleSession(id, classSessionId, principal.getId(), note);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xếp buổi học thử thành công.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/staff/trial-requests";
    }

    @PostMapping("/{id}/convert")
    public String convert(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String createdStudent = trialRequestService.convertToStudent(id, principal.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã chuyển đổi thành Học viên chính thức: " + createdStudent + ". Có thể ghi danh lớp ngay."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/staff/trial-requests";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(
            @PathVariable Long id,
            @RequestParam(required = false) String note,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            trialRequestService.cancel(id, principal.getId(), note);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy yêu cầu học thử.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/staff/trial-requests";
    }
}
