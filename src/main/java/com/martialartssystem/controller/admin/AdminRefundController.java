package com.martialartssystem.controller.admin;

import com.martialartssystem.enums.RefundRequestStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.finance.RefundService;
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
@RequestMapping("/admin/refunds")
public class AdminRefundController {

    private final RefundService refundService;

    public AdminRefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) RefundRequestStatus status, Model model) {
        model.addAttribute("refundRequests", refundService.findAllForAdmin(status));
        model.addAttribute("statuses", RefundRequestStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/refunds";
    }

    @PostMapping("/{id}/approve")
    public String approve(
            @PathVariable Long id,
            @RequestParam(required = false) String reviewNote,
            @RequestParam(required = false) Long redirectInvoiceId,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            refundService.approveRefundRequest(id, principal.getId(), reviewNote);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã phê duyệt hoàn tiền thành công! Hóa đơn đã chuyển Đã hoàn tiền và gói học/buổi tập liên kết đã được đóng."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return resolveRedirectTarget(redirectInvoiceId);
    }

    @PostMapping("/{id}/reject")
    public String reject(
            @PathVariable Long id,
            @RequestParam(required = false) String reviewNote,
            @RequestParam(required = false) Long redirectInvoiceId,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            refundService.rejectRefundRequest(id, principal.getId(), reviewNote);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã từ chối yêu cầu hoàn tiền và giữ nguyên hiệu lực hóa đơn."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return resolveRedirectTarget(redirectInvoiceId);
    }

    private String resolveRedirectTarget(Long redirectInvoiceId) {
        if (redirectInvoiceId != null) {
            return "redirect:/staff/invoices/" + redirectInvoiceId;
        }
        return "redirect:/admin/refunds";
    }
}
