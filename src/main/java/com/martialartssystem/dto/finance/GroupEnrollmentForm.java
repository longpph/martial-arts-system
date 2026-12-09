package com.martialartssystem.dto.finance;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class GroupEnrollmentForm {

    // Dành cho Staff ghi danh tại quầy; null khi Student tự ghi danh
    private Long studentProfileId;

    @NotNull(message = "Vui lòng chọn lớp học cố định.")
    private Long martialClassId;

    @NotNull(message = "Vui lòng chọn gói học phí nhóm.")
    private Long tuitionPackageId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DecimalMin(value = "0.00", message = "Giảm giá không được âm.")
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự.")
    private String notes;

    public Long getStudentProfileId() {
        return studentProfileId;
    }

    public void setStudentProfileId(Long studentProfileId) {
        this.studentProfileId = studentProfileId;
    }

    public Long getMartialClassId() {
        return martialClassId;
    }

    public void setMartialClassId(Long martialClassId) {
        this.martialClassId = martialClassId;
    }

    public Long getTuitionPackageId() {
        return tuitionPackageId;
    }

    public void setTuitionPackageId(Long tuitionPackageId) {
        this.tuitionPackageId = tuitionPackageId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
