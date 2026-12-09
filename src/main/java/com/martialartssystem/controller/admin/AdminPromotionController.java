package com.martialartssystem.controller.admin;

import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.progression.BeltPromotionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/promotions")
public class AdminPromotionController {

    private final BeltPromotionService beltPromotionService;

    public AdminPromotionController(BeltPromotionService beltPromotionService) {
        this.beltPromotionService = beltPromotionService;
    }

    @GetMapping
    public String listPromotions(
            @RequestParam(required = false) BeltPromotionStatus status,
            Model model
    ) {
        model.addAttribute("promotions", beltPromotionService.findAllForAdmin(status));
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", BeltPromotionStatus.values());
        return "admin/promotions";
    }

    @PostMapping("/{id}/approve")
    public String approve(
            @PathVariable Long id,
            @RequestParam(required = false) String adminNote,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String certCode = beltPromotionService.approvePromotion(principal.getId(), id, adminNote);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã phê duyệt thăng đai thành công và cấp chứng chỉ mã " + certCode + "."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/promotions";
    }

    @PostMapping("/{id}/reject")
    public String reject(
            @PathVariable Long id,
            @RequestParam(required = false) String adminNote,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            beltPromotionService.rejectPromotion(principal.getId(), id, adminNote);
            redirectAttributes.addFlashAttribute("successMessage", "Đã từ chối hồ sơ lên đai.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/promotions";
    }
}
