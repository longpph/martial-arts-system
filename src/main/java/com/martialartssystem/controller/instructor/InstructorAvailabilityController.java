package com.martialartssystem.controller.instructor;

import com.martialartssystem.dto.booking.InstructorAvailabilityForm;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.booking.PrivateSessionService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/instructor/availabilities")
public class InstructorAvailabilityController {

    private final PrivateSessionService privateSessionService;

    public InstructorAvailabilityController(PrivateSessionService privateSessionService) {
        this.privateSessionService = privateSessionService;
    }

    @GetMapping
    public String listAvailabilities(
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        model.addAttribute("availabilitiesView",
                privateSessionService.getInstructorAvailabilitiesView(principal.getId()));
        if (!model.containsAttribute("availabilityForm")) {
            model.addAttribute("availabilityForm", new InstructorAvailabilityForm());
        }
        return "instructor/availabilities";
    }

    @PostMapping
    public String createAvailability(
            @Valid @ModelAttribute("availabilityForm") InstructorAvailabilityForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("availabilitiesView",
                    privateSessionService.getInstructorAvailabilitiesView(principal.getId()));
            return "instructor/availabilities";
        }
        try {
            privateSessionService.createAvailability(principal.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm khung giờ rảnh kèm riêng 1-1.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/availabilities";
    }

    @PostMapping("/{id}/toggle")
    public String toggleAvailability(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            privateSessionService.toggleAvailability(principal.getId(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật trạng thái khung giờ rảnh.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/availabilities";
    }

    @PostMapping("/{id}/delete")
    public String deleteAvailability(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            privateSessionService.deleteAvailability(principal.getId(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa khung giờ rảnh.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/availabilities";
    }
}
