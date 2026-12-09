package com.martialartssystem.controller.student;

import com.martialartssystem.dto.booking.PrivateSessionBookingForm;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/student/private-sessions")
public class StudentPrivateSessionController {

    private final PrivateSessionService privateSessionService;

    public StudentPrivateSessionController(PrivateSessionService privateSessionService) {
        this.privateSessionService = privateSessionService;
    }

    @GetMapping
    public String privateSessionsPage(
            @RequestParam(required = false) Long instructorId,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        model.addAttribute("bookingView",
                privateSessionService.getStudentPrivateBookingView(principal.getId()));
        if (!model.containsAttribute("bookingForm")) {
            PrivateSessionBookingForm form = new PrivateSessionBookingForm();
            form.setInstructorProfileId(instructorId);
            form.setSessionDate(LocalDate.now().plusDays(1));
            model.addAttribute("bookingForm", form);
        }
        return "student/private-sessions";
    }

    @PostMapping
    public String createBooking(
            @Valid @ModelAttribute("bookingForm") PrivateSessionBookingForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("bookingView",
                    privateSessionService.getStudentPrivateBookingView(principal.getId()));
            return "student/private-sessions";
        }
        try {
            privateSessionService.bookPrivateSession(principal.getId(), form);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã gửi yêu cầu đặt lịch kèm riêng 1-1! Vui lòng chờ Huấn luyện viên xác nhận."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/private-sessions";
    }

    @PostMapping("/{id}/cancel")
    public String cancelBooking(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String message = privateSessionService.cancelByStudent(
                    principal.getId(), id, reason, LocalDateTime.now());
            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/private-sessions";
    }
}
