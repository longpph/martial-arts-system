package com.martialartssystem.controller.admin;

import com.martialartssystem.dto.catalog.BeltRankForm;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.service.catalog.BeltRankService;
import com.martialartssystem.service.catalog.MartialArtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/belt-ranks")
public class AdminBeltRankController {

    private final BeltRankService beltRankService;
    private final MartialArtService martialArtService;

    public AdminBeltRankController(BeltRankService beltRankService, MartialArtService martialArtService) {
        this.beltRankService = beltRankService;
        this.martialArtService = martialArtService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) Long martialArtId,
            @RequestParam(required = false) Long editId,
            Model model
    ) {
        populateModel(martialArtId, editId, model);
        if (!model.containsAttribute("beltRankForm")) {
            BeltRankForm form = editId != null ? beltRankService.buildEditForm(editId) : new BeltRankForm();
            if (editId == null && martialArtId != null) {
                form.setMartialArtId(martialArtId);
            }
            model.addAttribute("beltRankForm", form);
        }
        return "admin/belt-ranks";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("beltRankForm") BeltRankForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateModel(form.getMartialArtId(), null, model);
            return "admin/belt-ranks";
        }
        try {
            beltRankService.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm cấp đai mới thành công.");
            return "redirect:/admin/belt-ranks?martialArtId=" + form.getMartialArtId();
        } catch (BusinessRuleException ex) {
            bindError(ex, bindingResult);
            populateModel(form.getMartialArtId(), null, model);
            return "admin/belt-ranks";
        }
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("beltRankForm") BeltRankForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateModel(form.getMartialArtId(), id, model);
            return "admin/belt-ranks";
        }
        try {
            beltRankService.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật cấp đai thành công.");
            return "redirect:/admin/belt-ranks?martialArtId=" + form.getMartialArtId();
        } catch (BusinessRuleException ex) {
            bindError(ex, bindingResult);
            populateModel(form.getMartialArtId(), id, model);
            return "admin/belt-ranks";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(
            @PathVariable Long id,
            @RequestParam(required = false) Long martialArtId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            beltRankService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa cấp đai và tự động cập nhật lại thứ tự cấp bậc.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return martialArtId != null
                ? "redirect:/admin/belt-ranks?martialArtId=" + martialArtId
                : "redirect:/admin/belt-ranks";
    }

    @PostMapping("/reorder")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> reorder(
            @RequestParam Long martialArtId,
            @RequestParam("orderedIds") List<Long> orderedIds
    ) {
        List<BeltRank> updated = beltRankService.reorder(martialArtId, orderedIds);
        List<Map<String, Object>> items = updated.stream()
                .map(r -> Map.<String, Object>of("id", r.getId(), "levelOrder", r.getLevelOrder()))
                .toList();
        return ResponseEntity.ok(Map.of("status", "ok", "items", items));
    }

    private void populateModel(Long filterMartialArtId, Long editId, Model model) {
        model.addAttribute("beltArts", martialArtService.findActiveWithBeltSystem());
        model.addAttribute("beltRanks", beltRankService.findAll(filterMartialArtId));
        model.addAttribute("selectedMartialArtId", filterMartialArtId);
        model.addAttribute("editId", editId);
    }

    private void bindError(BusinessRuleException ex, BindingResult bindingResult) {
        if ("LEVEL_EXISTS".equals(ex.getErrorCode())) {
            bindingResult.rejectValue("levelOrder", "level.exists", ex.getMessage());
        } else if ("NO_BELT_SYSTEM".equals(ex.getErrorCode())) {
            bindingResult.rejectValue("martialArtId", "belt.unsupported", ex.getMessage());
        } else {
            bindingResult.reject("beltRank.error", ex.getMessage());
        }
    }
}
