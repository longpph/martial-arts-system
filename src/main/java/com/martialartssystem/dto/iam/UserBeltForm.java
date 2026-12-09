package com.martialartssystem.dto.iam;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class UserBeltForm {

    @NotNull(message = "Vui lòng chọn cấp đai.")
    private Long beltRankId;

    @NotNull(message = "Ngày đạt đai không được để trống.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate achievedDate = LocalDate.now();

    @Size(max = 50, message = "Mã chứng chỉ tối đa 50 ký tự.")
    private String certificateCode;

    private boolean current = true;

    @Size(max = 300, message = "Ghi chú tối đa 300 ký tự.")
    private String notes;

    public Long getBeltRankId() {
        return beltRankId;
    }

    public void setBeltRankId(Long beltRankId) {
        this.beltRankId = beltRankId;
    }

    public LocalDate getAchievedDate() {
        return achievedDate;
    }

    public void setAchievedDate(LocalDate achievedDate) {
        this.achievedDate = achievedDate;
    }

    public String getCertificateCode() {
        return certificateCode;
    }

    public void setCertificateCode(String certificateCode) {
        this.certificateCode = certificateCode;
    }

    public boolean isCurrent() {
        return current;
    }

    public void setCurrent(boolean current) {
        this.current = current;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
