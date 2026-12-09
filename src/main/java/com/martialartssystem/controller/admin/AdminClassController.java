package com.martialartssystem.controller.admin;

import com.martialartssystem.dto.training.AdminClassDetailDto;
import com.martialartssystem.dto.training.ClassScheduleForm;
import com.martialartssystem.dto.training.GenerateSessionsForm;
import com.martialartssystem.dto.training.MartialClassForm;
import com.martialartssystem.dto.training.SessionGenerationResultDto;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.SkillLevel;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.service.catalog.BeltRankService;
import com.martialartssystem.service.catalog.MartialArtService;
import com.martialartssystem.service.catalog.TrainingRoomService;
import com.martialartssystem.service.training.MartialClassService;
import com.martialartssystem.util.DateTimeUtil;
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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/admin/classes")
public class AdminClassController {

    private final MartialClassService martialClassService;
    private final MartialArtService martialArtService;
    private final BeltRankService beltRankService;
    private final TrainingRoomService trainingRoomService;

    public AdminClassController(
            MartialClassService martialClassService,
            MartialArtService martialArtService,
            BeltRankService beltRankService,
            TrainingRoomService trainingRoomService
    ) {
        this.martialClassService = martialClassService;
        this.martialArtService = martialArtService;
        this.beltRankService = beltRankService;
        this.trainingRoomService = trainingRoomService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) Long martialArtId,
            @RequestParam(required = false) MartialClassStatus status,
            @RequestParam(required = false) Long editId,
            Model model
    ) {
        if (editId != null) {
            return "redirect:/admin/classes/" + editId + "/edit";
        }
        model.addAttribute("classes", martialClassService.findAllForAdmin(martialArtId, status));
        model.addAttribute("martialArts", martialArtService.findAll());
        model.addAttribute("classStatuses", MartialClassStatus.values());
        model.addAttribute("selectedMartialArtId", martialArtId);
        model.addAttribute("selectedStatus", status);
        return "admin/classes";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        populateFormModel(null, model);
        if (!model.containsAttribute("classForm")) {
            model.addAttribute("classForm", defaultNewClassForm());
        }
        return "admin/class-form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        populateFormModel(id, model);
        if (!model.containsAttribute("classForm")) {
            model.addAttribute("classForm", martialClassService.buildEditForm(id));
        }
        return "admin/class-form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("classForm") MartialClassForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateFormModel(null, model);
            return "admin/class-form";
        }
        try {
            Long createdId = martialClassService.createClass(form);
            String msg = form.isOpenImmediately()
                    ? "Đã mở lớp học mới, lưu lịch cố định hàng tuần và chuyển sang Đang mở tuyển sinh!"
                    : "Đã tạo lớp học mới thành công. Bạn có thể quản lý chi tiết lịch và buổi học tại đây.";
            redirectAttributes.addFlashAttribute("successMessage", msg);
            return "redirect:/admin/classes/" + createdId;
        } catch (BusinessRuleException ex) {
            bindClassError(ex, bindingResult);
            populateFormModel(null, model);
            return "admin/class-form";
        }
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("classForm") MartialClassForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateFormModel(id, model);
            return "admin/class-form";
        }
        try {
            martialClassService.updateClass(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật thông tin lớp học thành công.");
            return "redirect:/admin/classes/" + id;
        } catch (BusinessRuleException ex) {
            bindClassError(ex, bindingResult);
            populateFormModel(id, model);
            return "admin/class-form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        AdminClassDetailDto detail = martialClassService.getAdminDetail(id);
        populateDetailModel(detail, model);
        if (!model.containsAttribute("scheduleForm")) {
            ClassScheduleForm scheduleForm = new ClassScheduleForm();
            scheduleForm.setDayOfWeek(1);
            model.addAttribute("scheduleForm", scheduleForm);
        }
        if (!model.containsAttribute("generateForm")) {
            GenerateSessionsForm generateForm = new GenerateSessionsForm();
            LocalDate defaultFrom = detail.startDate().isAfter(LocalDate.now())
                    ? detail.startDate()
                    : LocalDate.now();
            LocalDate defaultTo = detail.endDate() != null && detail.endDate().isBefore(defaultFrom.plusDays(30))
                    ? detail.endDate()
                    : defaultFrom.plusDays(30);
            generateForm.setFromDate(defaultFrom);
            generateForm.setToDate(defaultTo);
            model.addAttribute("generateForm", generateForm);
        }
        return "admin/class-detail";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(
            @PathVariable Long id,
            @RequestParam MartialClassStatus targetStatus,
            RedirectAttributes redirectAttributes
    ) {
        try {
            martialClassService.changeStatus(id, targetStatus);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã chuyển trạng thái lớp sang '" + targetStatus.getDisplayName() + "'."
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/classes/" + id;
    }

    @PostMapping("/{id}/schedules")
    public String addSchedule(
            @PathVariable Long id,
            @Valid @ModelAttribute("scheduleForm") ClassScheduleForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
            return "redirect:/admin/classes/" + id;
        }
        try {
            martialClassService.addSchedule(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Đã thêm khung lịch học cố định hàng tuần.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/classes/" + id;
    }

    @PostMapping("/{id}/schedules/{scheduleId}/delete")
    public String deleteSchedule(
            @PathVariable Long id,
            @PathVariable Long scheduleId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            martialClassService.deleteSchedule(id, scheduleId);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa khung lịch tuần.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/classes/" + id;
    }

    @PostMapping("/{id}/sessions/generate")
    public String generateSessions(
            @PathVariable Long id,
            @Valid @ModelAttribute("generateForm") GenerateSessionsForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage()
            );
            return "redirect:/admin/classes/" + id;
        }
        try {
            SessionGenerationResultDto result = martialClassService.generateSessions(id, form);
            String msg = "Đã sinh thành công " + result.createdCount() + " buổi học mới";
            if (result.skippedCount() > 0) {
                msg += " (bỏ qua " + result.skippedCount() + " buổi đã tồn tại trước đó)";
            }
            redirectAttributes.addFlashAttribute("successMessage", msg + ".");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/classes/" + id;
    }

    @PostMapping("/{id}/sessions/{sessionId}/cancel")
    public String cancelSession(
            @PathVariable Long id,
            @PathVariable Long sessionId,
            @RequestParam(required = false) String reason,
            RedirectAttributes redirectAttributes
    ) {
        try {
            martialClassService.cancelSession(id, sessionId, reason);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy buổi học thành công.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/classes/" + id;
    }

    private void populateFormModel(Long editId, Model model) {
        List<com.martialartssystem.dto.training.AdminClassSummaryDto> activeClasses =
                martialClassService.findAllForAdmin(null, null).stream()
                        .filter(c -> c.status() == MartialClassStatus.DRAFT
                                || c.status() == MartialClassStatus.OPEN
                                || c.status() == MartialClassStatus.IN_PROGRESS)
                        .toList();

        model.addAttribute("martialArts", martialArtService.findAll());
        model.addAttribute("instructors", martialClassService.findActiveInstructorsForGroup());
        model.addAttribute("rooms", trainingRoomService.findActiveGroupRooms());
        model.addAttribute("beltRanks", beltRankService.findAll(null));
        model.addAttribute("skillLevels", SkillLevel.values());
        model.addAttribute("daysOfWeek", DateTimeUtil.allDaysOfWeek());
        model.addAttribute("activeScheduleClasses", activeClasses);
        model.addAttribute("editId", editId);
    }

    private void populateDetailModel(AdminClassDetailDto detail, Model model) {
        model.addAttribute("classDetail", detail);
        model.addAttribute("daysOfWeek", DateTimeUtil.allDaysOfWeek());
        model.addAttribute("activeRooms", trainingRoomService.findActiveGroupRooms());
        model.addAttribute("eligibleInstructors",
                martialClassService.findEligibleGroupInstructorsByMartialArt(detail.martialArtId()));
    }

    private MartialClassForm defaultNewClassForm() {
        MartialClassForm form = new MartialClassForm();
        form.setStartDate(LocalDate.now());
        form.setSkillLevel(SkillLevel.ALL_LEVELS);
        form.setMaxStudents(20);
        form.setScheduleStartTime(LocalTime.of(18, 0));
        form.setScheduleEndTime(LocalTime.of(19, 30));
        form.setOpenImmediately(true);
        form.setAutoGenerateSessions(true);
        return form;
    }

    private void bindClassError(BusinessRuleException ex, BindingResult bindingResult) {
        switch (ex.getErrorCode()) {
            case "CLASS_CODE_EXISTS" -> bindingResult.rejectValue("classCode", "classCode.exists", ex.getMessage());
            case "INSTRUCTOR_SPECIALTY_REQUIRED", "INSTRUCTOR_NO_GROUP_PERMISSION", "INSTRUCTOR_INACTIVE" ->
                    bindingResult.rejectValue("instructorProfileId", "instructor.invalid", ex.getMessage());
            case "ROOM_NOT_ACTIVE", "ROOM_PRIVATE_NOT_ALLOWED", "EXCEEDS_ROOM_CAPACITY" ->
                    bindingResult.rejectValue("roomId", "room.invalid", ex.getMessage());
            case "MAX_STUDENTS_BELOW_ACTIVE" ->
                    bindingResult.rejectValue("maxStudents", "maxStudents.invalid", ex.getMessage());
            case "INVALID_DATE_RANGE" ->
                    bindingResult.rejectValue("endDate", "endDate.invalid", ex.getMessage());
            case "BELT_NOT_APPLICABLE", "BELT_MISMATCH", "BELT_ORDER_INVALID" ->
                    bindingResult.rejectValue("minBeltRankId", "belt.invalid", ex.getMessage());
            case "SCHEDULE_DAYS_REQUIRED", "SCHEDULE_REQUIRED" ->
                    bindingResult.rejectValue("scheduleDays", "scheduleDays.invalid", ex.getMessage());
            case "INVALID_TIME_RANGE" ->
                    bindingResult.rejectValue("scheduleEndTime", "scheduleTime.invalid", ex.getMessage());
            default -> bindingResult.reject("class.error", ex.getMessage());
        }
    }
}
