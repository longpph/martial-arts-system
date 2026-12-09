package com.martialartssystem.dto.iam;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class InstructorSpecialtyForm {

    @NotNull(message = "Vui lòng chọn bộ môn chuyên môn.")
    private Long martialArtId;

    private boolean canTeachGroup = true;

    private boolean canTeachPrivate = true;

    @Size(max = 255, message = "Ghi chú chuyên môn tối đa 255 ký tự.")
    private String qualificationNote;

    public Long getMartialArtId() {
        return martialArtId;
    }

    public void setMartialArtId(Long martialArtId) {
        this.martialArtId = martialArtId;
    }

    public boolean isCanTeachGroup() {
        return canTeachGroup;
    }

    public void setCanTeachGroup(boolean canTeachGroup) {
        this.canTeachGroup = canTeachGroup;
    }

    public boolean isCanTeachPrivate() {
        return canTeachPrivate;
    }

    public void setCanTeachPrivate(boolean canTeachPrivate) {
        this.canTeachPrivate = canTeachPrivate;
    }

    public String getQualificationNote() {
        return qualificationNote;
    }

    public void setQualificationNote(String qualificationNote) {
        this.qualificationNote = qualificationNote;
    }
}
