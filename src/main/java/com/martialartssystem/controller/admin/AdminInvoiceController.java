package com.martialartssystem.controller.admin;

import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.finance.InvoiceService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/invoices")
public class AdminInvoiceController {

    private final InvoiceService invoiceService;

    public AdminInvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping("/{id}/refund")
    public String refund(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            invoiceService.refundPaidInvoice(id, principal.getId(), reason);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Quản trị viên đã phê duyệt hoàn tiền hóa đơn thành công."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/staff/invoices/" + id;
    }
}
