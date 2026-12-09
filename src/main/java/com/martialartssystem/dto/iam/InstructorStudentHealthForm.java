package com.martialartssystem.dto.iam;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Form chuyên biệt cho Huấn luyện viên (ADR-006): chỉ cho phép cập nhật 3 chỉ số thể trạng & sức khỏe,
 * chặn tuyệt đối mass assignment lên thông tin định danh / tài khoản học viên.
 */
public class InstructorStudentHealthForm {

    @DecimalMin(value = "50.00", message = "Chiều cao phải từ 50 cm đến 250 cm.")
    @DecimalMax(value = "250.00", message = "Chiều cao phải từ 50 cm đến 250 cm.")
    private BigDecimal heightCm;

    @DecimalMin(value = "15.00", message = "Cân nặng phải từ 15 kg đến 250 kg.")
    @DecimalMax(value = "250.00", message = "Cân nặng phải từ 15 kg đến 250 kg.")
    private BigDecimal weightKg;

    @Size(max = 1000, message = "Ghi chú sức khỏe không được vượt quá 1000 ký tự.")
    private String medicalNotes;

    public InstructorStudentHealthForm() {
    }

    public InstructorStudentHealthForm(BigDecimal heightCm, BigDecimal weightKg, String medicalNotes) {
        this.heightCm = heightCm;
        this.weightKg = weightKg;
        this.medicalNotes = medicalNotes;
    }

    public BigDecimal getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(BigDecimal heightCm) {
        this.heightCm = heightCm;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public String getMedicalNotes() {
        return medicalNotes;
    }

    public void setMedicalNotes(String medicalNotes) {
        this.medicalNotes = medicalNotes;
    }
}
