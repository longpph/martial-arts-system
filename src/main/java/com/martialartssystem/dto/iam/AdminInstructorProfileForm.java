package com.martialartssystem.dto.iam;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Form DTO cho Admin cập nhật Hồ sơ Huấn luyện viên (kinh nghiệm, giá kèm 1-1, tiểu sử) theo ADR-006.
 */
public class AdminInstructorProfileForm {

    @Min(value = 0, message = "Số năm kinh nghiệm không được âm.")
    private Integer yearsOfExperience = 0;

    @DecimalMin(value = "0.00", message = "Đơn giá kèm 1-1 không được âm.")
    private BigDecimal privateHourlyRate;

    private boolean acceptingPrivate = true;

    @Size(max = 2000, message = "Tiểu sử HLV tối đa 2000 ký tự.")
    private String bio;

    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Integer yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public BigDecimal getPrivateHourlyRate() {
        return privateHourlyRate;
    }

    public void setPrivateHourlyRate(BigDecimal privateHourlyRate) {
        this.privateHourlyRate = privateHourlyRate;
    }

    public boolean isAcceptingPrivate() {
        return acceptingPrivate;
    }

    public void setAcceptingPrivate(boolean acceptingPrivate) {
        this.acceptingPrivate = acceptingPrivate;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
