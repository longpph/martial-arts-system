package com.martialartssystem.dto.booking;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

public class PrivateSessionBookingForm {

    @NotNull(message = "Vui lòng chọn Huấn luyện viên.")
    private Long instructorProfileId;

    @NotNull(message = "Vui lòng chọn bộ môn võ.")
    private Long martialArtId;

    private Long enrollmentId;

    @NotNull(message = "Vui lòng chọn ngày tập.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate sessionDate;

    @NotNull(message = "Vui lòng chọn giờ bắt đầu.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime startTime;

    @NotNull(message = "Vui lòng chọn giờ kết thúc.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime endTime;

    @Size(max = 500, message = "Mục tiêu buổi tập tối đa 500 ký tự.")
    private String goalNote;

    public Long getInstructorProfileId() {
        return instructorProfileId;
    }

    public void setInstructorProfileId(Long instructorProfileId) {
        this.instructorProfileId = instructorProfileId;
    }

    public Long getMartialArtId() {
        return martialArtId;
    }

    public void setMartialArtId(Long martialArtId) {
        this.martialArtId = martialArtId;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(Long enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDate sessionDate) {
        this.sessionDate = sessionDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getGoalNote() {
        return goalNote;
    }

    public void setGoalNote(String goalNote) {
        this.goalNote = goalNote;
    }
}
