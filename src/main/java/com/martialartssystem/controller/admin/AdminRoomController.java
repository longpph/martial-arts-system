package com.martialartssystem.controller.admin;

import com.martialartssystem.dto.catalog.TrainingRoomForm;
import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.service.catalog.TrainingRoomService;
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
@RequestMapping("/admin/rooms")
public class AdminRoomController {

    private final TrainingRoomService trainingRoomService;

    public AdminRoomController(TrainingRoomService trainingRoomService) {
        this.trainingRoomService = trainingRoomService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long editId, Model model) {
        populateModel(editId, model);
        if (!model.containsAttribute("roomForm")) {
            model.addAttribute("roomForm",
                    editId != null ? trainingRoomService.buildEditForm(editId) : new TrainingRoomForm());
        }
        return "admin/rooms";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("roomForm") TrainingRoomForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateModel(null, model);
            return "admin/rooms";
        }
        try {
            trainingRoomService.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm phòng tập mới thành công.");
            return "redirect:/admin/rooms";
        } catch (BusinessRuleException ex) {
            bindBusinessError(ex, bindingResult);
            populateModel(null, model);
            return "admin/rooms";
        }
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("roomForm") TrainingRoomForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateModel(id, model);
            return "admin/rooms";
        }
        try {
            trainingRoomService.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật phòng tập thành công.");
            return "redirect:/admin/rooms";
        } catch (BusinessRuleException ex) {
            bindBusinessError(ex, bindingResult);
            populateModel(id, model);
            return "admin/rooms";
        }
    }

    private void populateModel(Long editId, Model model) {
        model.addAttribute("rooms", trainingRoomService.findAll());
        model.addAttribute("roomTypes", RoomType.values());
        model.addAttribute("roomStatuses", RoomStatus.values());
        model.addAttribute("editId", editId);
    }

    private void bindBusinessError(BusinessRuleException ex, BindingResult bindingResult) {
        if ("CODE_EXISTS".equals(ex.getErrorCode())) {
            bindingResult.rejectValue("code", "code.exists", ex.getMessage());
        } else {
            bindingResult.reject("room.error", ex.getMessage());
        }
    }
}
