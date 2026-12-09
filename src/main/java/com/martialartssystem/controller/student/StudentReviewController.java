package com.martialartssystem.controller.student;

import com.martialartssystem.dto.progression.ReviewForm;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.progression.ReviewService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student/reviews")
public class StudentReviewController {

    private final ReviewService reviewService;

    public StudentReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public String reviewsPage(
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        model.addAttribute("reviewsView", reviewService.getStudentReviewsView(principal.getId()));
        return "student/reviews";
    }

    @PostMapping
    public String submitReview(
            @Valid @ModelAttribute ReviewForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
            return "redirect:/student/reviews";
        }
        try {
            reviewService.submitReview(principal.getId(), form);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Cảm ơn bạn đã gửi đánh giá trung thực! Đánh giá của bạn đã được cập nhật."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/reviews";
    }
}
