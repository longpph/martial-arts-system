package com.martialartssystem.controller.admin;

import com.martialartssystem.service.progression.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/reviews")
public class AdminReviewController {

    private final ReviewService reviewService;

    public AdminReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public String listReviews(Model model) {
        model.addAttribute("reviews", reviewService.findAllForAdmin());
        return "admin/reviews";
    }

    @PostMapping("/{id}/toggle-visibility")
    public String toggleVisibility(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        boolean visible = reviewService.toggleVisibility(id);
        redirectAttributes.addFlashAttribute(
                "successMessage",
                visible ? "Đã hiển thị lại đánh giá trên trang công khai." : "Đã ẩn đánh giá khỏi trang công khai."
        );
        return "redirect:/admin/reviews";
    }
}
