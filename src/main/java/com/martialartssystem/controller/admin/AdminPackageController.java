package com.martialartssystem.controller.admin;

import com.martialartssystem.dto.finance.TuitionPackageForm;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.service.catalog.MartialArtService;
import com.martialartssystem.service.finance.TuitionPackageService;
import jakarta.validation.Valid;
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
@RequestMapping("/admin/packages")
public class AdminPackageController {

    private final TuitionPackageService tuitionPackageService;
    private final MartialArtService martialArtService;

    public AdminPackageController(
            TuitionPackageService tuitionPackageService,
            MartialArtService martialArtService
    ) {
        this.tuitionPackageService = tuitionPackageService;
        this.martialArtService = martialArtService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long editId, Model model) {
        populateModel(editId, model);
        if (!model.containsAttribute("packageForm")) {
            model.addAttribute("packageForm",
                    editId != null ? tuitionPackageService.buildEditForm(editId) : new TuitionPackageForm());
        }
        return "admin/packages";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("packageForm") TuitionPackageForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateModel(null, model);
            return "admin/packages";
        }
        try {
            tuitionPackageService.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm gói học phí mới thành công.");
            return "redirect:/admin/packages";
        } catch (BusinessRuleException ex) {
            bindError(ex, bindingResult);
            populateModel(null, model);
            return "admin/packages";
        }
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("packageForm") TuitionPackageForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateModel(id, model);
            return "admin/packages";
        }
        try {
            tuitionPackageService.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật gói học phí thành công.");
            return "redirect:/admin/packages";
        } catch (BusinessRuleException ex) {
            bindError(ex, bindingResult);
            populateModel(id, model);
            return "admin/packages";
        }
    }

    @PostMapping("/{id}/toggle-active")
    public String toggleActive(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        tuitionPackageService.toggleActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã thay đổi trạng thái gói học phí.");
        return "redirect:/admin/packages";
    }

    private void populateModel(Long editId, Model model) {
        model.addAttribute("packages", tuitionPackageService.findAll());
        model.addAttribute("martialArts", martialArtService.findAll());
        model.addAttribute("packageTypes", PackageType.values());
        model.addAttribute("editId", editId);
    }

    private void bindError(BusinessRuleException ex, BindingResult bindingResult) {
        switch (ex.getErrorCode()) {
            case "CODE_EXISTS" -> bindingResult.rejectValue("code", "code.exists", ex.getMessage());
            case "DURATION_REQUIRED" -> bindingResult.rejectValue("durationDays", "duration.required", ex.getMessage());
            case "SESSIONS_REQUIRED" -> bindingResult.rejectValue("totalSessions", "sessions.required", ex.getMessage());
            default -> bindingResult.reject("package.error", ex.getMessage());
        }
    }
}
