package com.martialartssystem.controller.student;

import com.martialartssystem.dto.finance.RefundRequestForm;
import com.martialartssystem.enums.PaymentMethod;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.common.UserMessageService;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/student/invoices")
public class StudentInvoiceController {

    private static final String BANK_DISPLAY_INFO =
            "Ngân hàng Vietcombank — STK: 0071001234567 — Chủ TK: LAC VIET VO DUONG";
    private static final List<PaymentMethod> REFUND_METHODS =
            List.of(PaymentMethod.BANK_TRANSFER, PaymentMethod.CASH);

    private final InvoiceService invoiceService;
    private final PaymentService paymentService;
    private final RefundService refundService;
    private final UserMessageService userMessageService;

    public StudentInvoiceController(
            InvoiceService invoiceService,
            PaymentService paymentService,
            RefundService refundService,
            UserMessageService userMessageService
    ) {
        this.invoiceService = invoiceService;
        this.paymentService = paymentService;
        this.refundService = refundService;
        this.userMessageService = userMessageService;
    }

    @GetMapping
    public String myInvoices(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("invoices", invoiceService.findByStudentUserId(principal.getId()));
        return "student/invoices";
    }

    @GetMapping("/{id}")
    public String detail(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        prepareDetailModel(id, principal.getId(), model);
        return "student/invoice-detail";
    }

    @PostMapping("/{id}/bank-transfer-proof")
    public String submitBankTransferProof(
            @PathVariable Long id,
            @RequestParam(value = "proofImage", required = false) MultipartFile proofImage,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            paymentService.submitStudentBankTransferProof(id, principal.getId(), proofImage);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã gửi hình ảnh minh chứng chuyển khoản! Vui lòng chờ Lễ tân xác nhận và kích hoạt khóa học."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", userMessageService.resolve(ex));
        }
        return "redirect:/student/invoices/" + id;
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
            prepareDetailModel(id, principal.getId(), model);
            return "student/invoice-detail";
        }
        try {
            refundService.createRefundRequest(id, refundForm, principal.getId(), false);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    userMessageService.getOrFallback(
                            "student.refund.submitSuccess",
                            null,
                            "Đã gửi yêu cầu hoàn tiền thành công! Vui lòng chờ Quản trị viên xem xét và phê duyệt."
                    )
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", userMessageService.resolve(ex));
        }
        return "redirect:/student/invoices/" + id;
    }

    @PostMapping("/{id}/refund-requests/{requestId}/cancel")
    public String cancelRefundRequest(
            @PathVariable Long id,
            @PathVariable Long requestId,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            refundService.cancelRefundRequest(requestId, principal.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    userMessageService.getOrFallback(
                            "student.refund.cancelSuccess",
                            null,
                            "Đã hủy yêu cầu hoàn tiền thành công."
                    )
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", userMessageService.resolve(ex));
        }
        return "redirect:/student/invoices/" + id;
    }

    private void prepareDetailModel(Long invoiceId, Long studentUserId, Model model) {
        model.addAttribute("invoice", invoiceService.getDetailForStudent(invoiceId, studentUserId));
        model.addAttribute("bankDisplayInfo", BANK_DISPLAY_INFO);
        model.addAttribute("refundMethods", REFUND_METHODS);
        if (!model.containsAttribute("refundForm")) {
            model.addAttribute("refundForm", new RefundRequestForm());
        }
    }
}
