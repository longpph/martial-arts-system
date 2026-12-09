package com.martialartssystem.controller.student;

import com.martialartssystem.dto.catalog.PublicHomeOverviewDto;
import com.martialartssystem.dto.finance.GroupEnrollmentForm;
import com.martialartssystem.dto.finance.PrivatePackageEnrollmentForm;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/student/enrollments")
public class StudentEnrollmentController {

    private final EnrollmentService enrollmentService;
    private final MartialClassService martialClassService;
    private final PublicCatalogService publicCatalogService;

    public StudentEnrollmentController(
            EnrollmentService enrollmentService,
            MartialClassService martialClassService,
            PublicCatalogService publicCatalogService
    ) {
        this.enrollmentService = enrollmentService;
        this.martialClassService = martialClassService;
        this.publicCatalogService = publicCatalogService;
    }

    @GetMapping
    public String myEnrollments(
            @RequestParam(required = false) Long packageId,
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        List<PublicHomeOverviewDto.PackageCardDto> groupPackages = publicCatalogService.getActiveGroupPackages();
        List<PublicHomeOverviewDto.PackageCardDto> privatePackages =
                publicCatalogService.getActivePackages(PackageType.PRIVATE_1ON1);

        model.addAttribute("enrollments", enrollmentService.findByStudentUserId(principal.getId()));
        model.addAttribute("transfers", enrollmentService.findTransfersByStudentUserId(principal.getId()));
        model.addAttribute("openClasses", martialClassService.findPublicClasses(null, null));
        model.addAttribute("groupPackages", groupPackages);
        model.addAttribute("privatePackages", privatePackages);
        model.addAttribute("privateInstructors", publicCatalogService.getActiveInstructors(null, true));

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
        return "student/enrollments";
    }

    @PostMapping("/group")
    public String enrollGroup(
            @Valid @ModelAttribute("groupForm") GroupEnrollmentForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
            return "redirect:/student/enrollments";
        }
        try {
            Long invoiceId = enrollmentService.enrollGroupClass(form, principal.getId(), false);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã đăng ký lớp học cố định thành công. Vui lòng hoàn tất thanh toán hóa đơn để kích hoạt khóa học."
            );
            return "redirect:/student/invoices/" + invoiceId;
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/student/enrollments";
        }
    }

    @PostMapping("/private-package")
    public String enrollPrivatePackage(
            @Valid @ModelAttribute("privateForm") PrivatePackageEnrollmentForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails principal,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
            return "redirect:/student/enrollments";
        }
        try {
            Long invoiceId = enrollmentService.enrollPrivatePackage(form, principal.getId(), false);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã đăng ký gói kèm riêng 1-1. Vui lòng hoàn tất thanh toán hóa đơn để kích hoạt số buổi."
            );
            return "redirect:/student/invoices/" + invoiceId;
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/student/enrollments";
        }
    }
}
