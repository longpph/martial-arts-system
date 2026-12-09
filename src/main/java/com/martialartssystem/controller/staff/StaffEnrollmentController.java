package com.martialartssystem.controller.staff;

import com.martialartssystem.dto.catalog.PublicHomeOverviewDto;
import com.martialartssystem.dto.finance.ClassTransferForm;
import com.martialartssystem.dto.finance.EnrollmentSummaryDto;
import com.martialartssystem.dto.finance.GroupEnrollmentForm;
import com.martialartssystem.dto.finance.PauseEnrollmentForm;
import com.martialartssystem.dto.finance.PrivatePackageEnrollmentForm;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.catalog.PublicCatalogService;
import com.martialartssystem.service.finance.EnrollmentService;
import com.martialartssystem.service.training.MartialClassService;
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
import java.util.List;

@Controller
@RequestMapping("/staff/enrollments")
public class StaffEnrollmentController {

    private final EnrollmentService enrollmentService;
    private final MartialClassService martialClassService;
    private final PublicCatalogService publicCatalogService;

    public StaffEnrollmentController(
            EnrollmentService enrollmentService,
            MartialClassService martialClassService,
            PublicCatalogService publicCatalogService
    ) {
        this.enrollmentService = enrollmentService;
        this.martialClassService = martialClassService;
        this.publicCatalogService = publicCatalogService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) EnrollmentStatus status, Model model) {
        model.addAttribute("enrollments", enrollmentService.findAllForStaff(status));
        model.addAttribute("statuses", EnrollmentStatus.values());
        model.addAttribute("selectedStatus", status);
        return "staff/enrollments";
    }

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Long packageId, Model model) {
        List<PublicHomeOverviewDto.PackageCardDto> groupPackages = publicCatalogService.getActiveGroupPackages();
        List<PublicHomeOverviewDto.PackageCardDto> privatePackages =
                publicCatalogService.getActivePackages(PackageType.PRIVATE_1ON1);
        populateNewFormModel(model, groupPackages, privatePackages);
        if (!model.containsAttribute("groupForm")) {
            GroupEnrollmentForm groupForm = new GroupEnrollmentForm();
            groupForm.setStartDate(LocalDate.now());
            if (packageId != null && groupPackages.stream().anyMatch(p -> packageId.equals(p.id()))) {
                groupForm.setTuitionPackageId(packageId);
            }
            model.addAttribute("groupForm", groupForm);
        }
        if (!model.containsAttribute("privateForm")) {
            PrivatePackageEnrollmentForm privateForm = new PrivatePackageEnrollmentForm();
            privateForm.setStartDate(LocalDate.now());
            if (packageId != null && privatePackages.stream().anyMatch(p -> packageId.equals(p.id()))) {
                privateForm.setTuitionPackageId(packageId);
            }
            model.addAttribute("privateForm", privateForm);
        }
        return "staff/enrollment-form";
    }

    @PostMapping("/group")
    public String createGroupEnrollment(
            @Valid @ModelAttribute("groupForm") GroupEnrollmentForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateNewFormModel(model);
            if (!model.containsAttribute("privateForm")) {
                PrivatePackageEnrollmentForm privateForm = new PrivatePackageEnrollmentForm();
                privateForm.setStartDate(LocalDate.now());
                model.addAttribute("privateForm", privateForm);
            }
            return "staff/enrollment-form";
        }
        try {
            Long invoiceId = enrollmentService.enrollGroupClass(form, principal.getId(), true);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã tạo ghi danh lớp cố định & sinh hóa đơn học phí. Vui lòng thu đủ 1 lần để kích hoạt."
            );
            return "redirect:/staff/invoices/" + invoiceId;
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/staff/enrollments/new";
        }
    }

    @PostMapping("/private-package")
    public String createPrivateEnrollment(
            @Valid @ModelAttribute("privateForm") PrivatePackageEnrollmentForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateNewFormModel(model);
            if (!model.containsAttribute("groupForm")) {
                GroupEnrollmentForm groupForm = new GroupEnrollmentForm();
                groupForm.setStartDate(LocalDate.now());
                model.addAttribute("groupForm", groupForm);
            }
            return "staff/enrollment-form";
        }
        try {
            Long invoiceId = enrollmentService.enrollPrivatePackage(form, principal.getId(), true);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã tạo gói kèm riêng 1-1 & sinh hóa đơn học phí."
            );
            return "redirect:/staff/invoices/" + invoiceId;
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/staff/enrollments/new";
        }
    }

    @GetMapping("/{id}/transfer")
    public String showTransferForm(@PathVariable Long id, Model model) {
        EnrollmentSummaryDto enrollment = enrollmentService.getSummaryForStaff(id);
        model.addAttribute("enrollment", enrollment);
        model.addAttribute("openClasses", martialClassService.findPublicClasses(null, null));
        model.addAttribute("transfers", enrollmentService.findTransfersByEnrollmentId(id));
        if (!model.containsAttribute("transferForm")) {
            model.addAttribute("transferForm", new ClassTransferForm());
        }
        return "staff/transfer-form";
    }

    @PostMapping("/{id}/transfer")
    public String transferClass(
            @PathVariable Long id,
            @Valid @ModelAttribute("transferForm") ClassTransferForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
            return "redirect:/staff/enrollments/" + id + "/transfer";
        }
        try {
            enrollmentService.transferClass(id, form, principal.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã chuyển lớp học thành công."
            );
            return "redirect:/staff/enrollments";
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/staff/enrollments/" + id + "/transfer";
        }
    }

    @PostMapping("/{id}/pause")
    public String pause(
            @PathVariable Long id,
            @Valid @ModelAttribute PauseEnrollmentForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
            return "redirect:/staff/enrollments";
        }
        try {
            enrollmentService.pauseEnrollment(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã duyệt bảo lưu gói lớp nhóm thành công.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/staff/enrollments";
    }

    @PostMapping("/{id}/resume")
    public String resume(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            enrollmentService.resumeEnrollment(id, LocalDate.now());
            redirectAttributes.addFlashAttribute("successMessage", "Đã mở lại gói học và tự động cộng bù ngày bảo lưu thực tế.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/staff/enrollments";
    }

    private void populateNewFormModel(Model model) {
        populateNewFormModel(
                model,
                publicCatalogService.getActiveGroupPackages(),
                publicCatalogService.getActivePackages(PackageType.PRIVATE_1ON1)
        );
    }

    private void populateNewFormModel(
            Model model,
            List<PublicHomeOverviewDto.PackageCardDto> groupPackages,
            List<PublicHomeOverviewDto.PackageCardDto> privatePackages
    ) {
        model.addAttribute("students", enrollmentService.findActiveStudents());
        model.addAttribute("openClasses", martialClassService.findPublicClasses(null, null));
        model.addAttribute("groupPackages", groupPackages);
        model.addAttribute("privatePackages", privatePackages);
        model.addAttribute("privateInstructors", publicCatalogService.getActiveInstructors(null, true));
    }
}
