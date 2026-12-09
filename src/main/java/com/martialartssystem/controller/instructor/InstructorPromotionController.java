package com.martialartssystem.controller.instructor;

import com.martialartssystem.dto.progression.BeltPromotionGradeForm;
import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.progression.BeltPromotionService;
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

@Controller
@RequestMapping("/instructor/promotions")
public class InstructorPromotionController {

    private final BeltPromotionService beltPromotionService;

    public InstructorPromotionController(BeltPromotionService beltPromotionService) {
        this.beltPromotionService = beltPromotionService;
    }

    @GetMapping
    public String promotionsPage(
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        model.addAttribute("promotionsView",
                beltPromotionService.getInstructorPromotionsView(principal.getId()));
        return "instructor/promotions";
    }

    @PostMapping("/nominate")
    public String nominate(
            @RequestParam Long studentProfileId,
            @RequestParam Long martialArtId,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            beltPromotionService.nominateStudent(principal.getId(), studentProfileId, martialArtId, false);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã đề xuất học viên lên đai thành công (miễn phí). Hãy chọn buổi tập cuối giờ để kiểm tra."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/promotions";
    }

    @PostMapping("/{id}/schedule")
    public String schedule(
            @PathVariable Long id,
            @RequestParam(required = false) String sessionKey,
            @RequestParam(required = false) Long classSessionId,
            @RequestParam(required = false) Long privateSessionId,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        Long resolvedClassId = classSessionId;
        Long resolvedPrivateId = privateSessionId;

        if (sessionKey != null && !sessionKey.isBlank()) {
            try {
                if (sessionKey.startsWith("CLASS:")) {
                    resolvedClassId = Long.valueOf(sessionKey.substring("CLASS:".length()).trim());
                    resolvedPrivateId = null;
                } else if (sessionKey.startsWith("PRIVATE:")) {
                    resolvedPrivateId = Long.valueOf(sessionKey.substring("PRIVATE:".length()).trim());
                    resolvedClassId = null;
                }
            } catch (NumberFormatException ex) {
                redirectAttributes.addFlashAttribute("errorMessage", "Mã buổi tập kiểm tra không hợp lệ.");
                return "redirect:/instructor/promotions";
            }
        }

        try {
            beltPromotionService.schedulePromotion(principal.getId(), id, resolvedClassId, resolvedPrivateId, false);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hẹn buổi tập cuối giờ để kiểm tra lên đai.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/promotions";
    }

    @PostMapping("/{id}/grade")
    public String grade(
            @PathVariable Long id,
            @Valid @ModelAttribute BeltPromotionGradeForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
            return "redirect:/instructor/promotions";
        }

        try {
            BeltPromotionStatus result = beltPromotionService.gradePromotion(principal.getId(), id, form, false);
            if (result == BeltPromotionStatus.PENDING_APPROVAL) {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Đã lưu kết quả ĐẠT và gửi hồ sơ lên Quản trị viên phê duyệt cấp đai."
                );
            } else {
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Đã lưu kết quả CHƯA ĐẠT. Học viên có thể tiếp tục rèn luyện cho lần đề xuất sau."
                );
            }
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/promotions";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            beltPromotionService.cancelPromotion(principal.getId(), id, false);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy đề xuất lên đai.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/instructor/promotions";
    }
}
