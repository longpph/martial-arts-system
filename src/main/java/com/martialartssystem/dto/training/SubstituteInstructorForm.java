package com.martialartssystem.dto.training;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SubstituteInstructorForm {

    @NotNull(message = "Vui lòng chọn Huấn luyện viên dạy thay.")
    private Long instructorProfileId;

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự.")
    private String note;

    public Long getInstructorProfileId() {
        return instructorProfileId;
    }

    public void setInstructorProfileId(Long instructorProfileId) {
        this.instructorProfileId = instructorProfileId;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
