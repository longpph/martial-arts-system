package com.martialartssystem.controller.admin;

import com.martialartssystem.dto.catalog.MartialArtForm;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.service.catalog.MartialArtService;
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
@RequestMapping("/admin/martial-arts")
public class AdminMartialArtController {

    private final MartialArtService martialArtService;

    public AdminMartialArtController(MartialArtService martialArtService) {
        this.martialArtService = martialArtService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("martialArts", martialArtService.findAll());
        model.addAttribute("editId", editId);
        if (!model.containsAttribute("martialArtForm")) {
            model.addAttribute("martialArtForm",
                    editId != null ? martialArtService.buildEditForm(editId) : new MartialArtForm());
        }
        return "admin/martial-arts";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("martialArtForm") MartialArtForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("martialArts", martialArtService.findAll());
            return "admin/martial-arts";
        }
        try {
            martialArtService.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm bộ môn võ mới thành công.");
            return "redirect:/admin/martial-arts";
        } catch (BusinessRuleException ex) {
            bindBusinessError(ex, bindingResult);
            model.addAttribute("martialArts", martialArtService.findAll());
            return "admin/martial-arts";
        }
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("martialArtForm") MartialArtForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("martialArts", martialArtService.findAll());
            model.addAttribute("editId", id);
            return "admin/martial-arts";
        }
        try {
            martialArtService.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật bộ môn võ thành công.");
            return "redirect:/admin/martial-arts";
        } catch (BusinessRuleException ex) {
            bindBusinessError(ex, bindingResult);
            model.addAttribute("martialArts", martialArtService.findAll());
            model.addAttribute("editId", id);
            return "admin/martial-arts";
        }
    }

    @PostMapping("/{id}/toggle-active")
    public String toggleActive(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        martialArtService.toggleActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã thay đổi trạng thái hoạt động của bộ môn.");
        return "redirect:/admin/martial-arts";
    }

    private void bindBusinessError(BusinessRuleException ex, BindingResult bindingResult) {
        if ("CODE_EXISTS".equals(ex.getErrorCode())) {
            bindingResult.rejectValue("code", "code.exists", ex.getMessage());
        } else if ("NAME_EXISTS".equals(ex.getErrorCode())) {
            bindingResult.rejectValue("name", "name.exists", ex.getMessage());
        } else {
            bindingResult.reject("martialArt.error", ex.getMessage());
        }
    }
}
