package com.martialartssystem.dto.training;

import com.martialartssystem.enums.SkillLevel;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class MartialClassForm {

    @NotBlank(message = "Mã lớp học không được để trống.")
    @Size(max = 30, message = "Mã lớp học tối đa 30 ký tự.")
    private String classCode;

    @NotBlank(message = "Tên lớp học không được để trống.")
    @Size(max = 150, message = "Tên lớp học tối đa 150 ký tự.")
    private String name;

    @NotNull(message = "Vui lòng chọn bộ môn võ.")
    private Long martialArtId;

    @NotNull(message = "Vui lòng chọn Huấn luyện viên phụ trách.")
    private Long instructorProfileId;

    @NotNull(message = "Vui lòng chọn phòng / sàn tập mặc định.")
    private Long roomId;

    @NotNull(message = "Vui lòng chọn cấp độ lớp.")
    private SkillLevel skillLevel = SkillLevel.ALL_LEVELS;

    private Long minBeltRankId;

    private Long maxBeltRankId;

    @NotNull(message = "Vui lòng nhập sĩ số tối đa.")
    @Min(value = 1, message = "Sĩ số tối đa phải lớn hơn hoặc bằng 1.")
    private Integer maxStudents = 20;

    @NotNull(message = "Vui lòng chọn ngày khai giảng.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Size(max = 2000, message = "Mô tả lớp học tối đa 2000 ký tự.")
    private String description;

    private List<Integer> scheduleDays = new ArrayList<>();

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime scheduleStartTime;

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime scheduleEndTime;

    private boolean openImmediately;

    private boolean autoGenerateSessions;

    public String getClassCode() {
        return classCode;
    }

    public void setClassCode(String classCode) {
        this.classCode = classCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getMartialArtId() {
        return martialArtId;
    }

    public void setMartialArtId(Long martialArtId) {
        this.martialArtId = martialArtId;
    }

    public Long getInstructorProfileId() {
        return instructorProfileId;
    }

    public void setInstructorProfileId(Long instructorProfileId) {
        this.instructorProfileId = instructorProfileId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public SkillLevel getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(SkillLevel skillLevel) {
        this.skillLevel = skillLevel;
    }

    public Long getMinBeltRankId() {
        return minBeltRankId;
    }

    public void setMinBeltRankId(Long minBeltRankId) {
        this.minBeltRankId = minBeltRankId;
    }

    public Long getMaxBeltRankId() {
        return maxBeltRankId;
    }

    public void setMaxBeltRankId(Long maxBeltRankId) {
        this.maxBeltRankId = maxBeltRankId;
    }

    public Integer getMaxStudents() {
        return maxStudents;
    }

    public void setMaxStudents(Integer maxStudents) {
        this.maxStudents = maxStudents;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Integer> getScheduleDays() {
        return scheduleDays;
    }

    public void setScheduleDays(List<Integer> scheduleDays) {
        this.scheduleDays = scheduleDays != null ? scheduleDays : new ArrayList<>();
    }

    public LocalTime getScheduleStartTime() {
        return scheduleStartTime;
    }

    public void setScheduleStartTime(LocalTime scheduleStartTime) {
        this.scheduleStartTime = scheduleStartTime;
    }

    public LocalTime getScheduleEndTime() {
        return scheduleEndTime;
    }

    public void setScheduleEndTime(LocalTime scheduleEndTime) {
        this.scheduleEndTime = scheduleEndTime;
    }

    public boolean isOpenImmediately() {
        return openImmediately;
    }

    public void setOpenImmediately(boolean openImmediately) {
        this.openImmediately = openImmediately;
    }

    public boolean isAutoGenerateSessions() {
        return autoGenerateSessions;
    }

    public void setAutoGenerateSessions(boolean autoGenerateSessions) {
        this.autoGenerateSessions = autoGenerateSessions;
    }
}
