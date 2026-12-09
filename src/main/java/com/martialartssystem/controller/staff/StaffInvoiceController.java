package com.martialartssystem.controller.staff;

import com.martialartssystem.dto.finance.RefundRequestForm;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.PaymentMethod;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.finance.InvoiceService;
import com.martialartssystem.service.finance.PaymentService;
import com.martialartssystem.service.finance.RefundService;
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

import java.util.List;

@Controller
@RequestMapping("/staff/invoices")
public class StaffInvoiceController {

    private static final List<PaymentMethod> OFFLINE_METHODS =
            List.of(PaymentMethod.CASH, PaymentMethod.BANK_TRANSFER);

    private final InvoiceService invoiceService;
    private final PaymentService paymentService;
    private final RefundService refundService;

    public StaffInvoiceController(
            InvoiceService invoiceService,
            PaymentService paymentService,
            RefundService refundService
    ) {
        this.invoiceService = invoiceService;
        this.paymentService = paymentService;
        this.refundService = refundService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) InvoiceStatus status, Model model) {
        model.addAttribute("invoices", invoiceService.findAllForStaff(status));
        model.addAttribute("statuses", InvoiceStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("offlineMethods", OFFLINE_METHODS);
        return "staff/invoices";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        prepareDetailModel(id, model);
        return "staff/invoice-detail";
    }

    @PostMapping("/{id}/confirm-payment")
    public String confirmPayment(
            @PathVariable Long id,
            @RequestParam PaymentMethod paymentMethod,
            @RequestParam(required = false) String transactionRef,
            @RequestParam(required = false) String note,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            paymentService.confirmOfflinePaymentByStaff(id, paymentMethod, transactionRef, note, principal.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã xác nhận thu học phí đủ 1 lần! Hóa đơn chuyển Đã thanh toán và khóa học đã được kích hoạt."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/staff/invoices/" + id;
    }

    @PostMapping("/{id}/refund-request")
    public String submitRefundRequest(
            @PathVariable Long id,
            @Valid @ModelAttribute("refundForm") RefundRequestForm refundForm,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepareDetailModel(id, model);
            return "staff/invoice-detail";
        }
        try {
            refundService.createRefundRequest(id, refundForm, principal.getId(), true);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã lập yêu cầu hoàn tiền cho hóa đơn và chuyển Quản trị viên phê duyệt."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/staff/invoices/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancelUnpaid(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            invoiceService.cancelUnpaidInvoice(id, principal.getId(), reason);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy hóa đơn chưa thanh toán.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/staff/invoices/" + id;
    }

    private void prepareDetailModel(Long invoiceId, Model model) {
        model.addAttribute("invoice", invoiceService.getDetailForStaff(invoiceId));
        model.addAttribute("offlineMethods", OFFLINE_METHODS);
        if (!model.containsAttribute("refundForm")) {
            model.addAttribute("refundForm", new RefundRequestForm());
        }
    }
}
