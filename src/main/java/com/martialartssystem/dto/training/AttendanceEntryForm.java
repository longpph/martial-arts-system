package com.martialartssystem.dto.training;

import com.martialartssystem.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AttendanceEntryForm {

    @NotNull
    private Long studentProfileId;

    @NotNull(message = "Vui lòng chọn trạng thái điểm danh.")
    private AttendanceStatus status = AttendanceStatus.PRESENT;

    @Size(max = 500, message = "Nhận xét buổi tập tối đa 500 ký tự.")
    private String instructorNote;

    public Long getStudentProfileId() {
        return studentProfileId;
    }

    public void setStudentProfileId(Long studentProfileId) {
        this.studentProfileId = studentProfileId;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    public String getInstructorNote() {
        return instructorNote;
    }

    public void setInstructorNote(String instructorNote) {
        this.instructorNote = instructorNote;
    }
}
