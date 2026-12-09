package com.martialartssystem.dto.auth;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.enums.Gender;
import com.martialartssystem.validator.ValidBirthDate;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Form DTO chỉ chứa các trường người dùng được phép tự cập nhật trên /profile (ADR-006).
 */
public class ProfileUpdateForm {

    @NotBlank(message = "Họ và tên không được để trống.")
    @Size(min = 2, max = 120, message = "Họ và tên phải từ 2 đến 120 ký tự.")
    @Pattern(
            regexp = "^$|" + AppConstants.PERSON_NAME_REGEX,
            message = "Họ và tên chỉ được chứa chữ cái tiếng Việt và khoảng trắng, không chứa số hoặc ký tự đặc biệt."
    )
    private String fullName;

    @Pattern(
            regexp = "^$|" + AppConstants.VIETNAM_PHONE_REGEX,
            message = "Số điện thoại Việt Nam không hợp lệ (ví dụ: 0901234567 hoặc +84901234567)."
    )
    private String phone;

    @ValidBirthDate
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    private Gender gender;

    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự.")
    private String address;

    // Thông tin mở rộng dành cho tài khoản có hồ sơ Học viên
    @DecimalMin(value = "50.00", message = "Chiều cao không hợp lệ.")
    @DecimalMax(value = "250.00", message = "Chiều cao không hợp lệ.")
    private BigDecimal heightCm;

    @DecimalMin(value = "15.00", message = "Cân nặng không hợp lệ.")
    @DecimalMax(value = "250.00", message = "Cân nặng không hợp lệ.")
    private BigDecimal weightKg;

    @Size(max = 1000, message = "Ghi chú sức khỏe tối đa 1000 ký tự.")
    private String medicalNotes;

    @Size(max = 120, message = "Tên phụ huynh/người giám hộ tối đa 120 ký tự.")
    @Pattern(
            regexp = "^$|" + AppConstants.PERSON_NAME_REGEX,
            message = "Tên phụ huynh/người giám hộ chỉ được chứa chữ cái tiếng Việt và khoảng trắng."
    )
    private String guardianName;

    @Pattern(
            regexp = "^$|" + AppConstants.VIETNAM_PHONE_REGEX,
            message = "Số điện thoại người giám hộ không hợp lệ (ví dụ: 0901234567 hoặc +84901234567)."
    )
    private String guardianPhone;

    // Thông tin giới thiệu dành cho tài khoản có hồ sơ Huấn luyện viên
    @Size(max = 2000, message = "Tiểu sử HLV tối đa 2000 ký tự.")
    private String instructorBio;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName != null ? fullName.trim() : null;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone.trim() : null;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    public String getGuardianName() {
        return guardianName;
    }

    public void setGuardianName(String guardianName) {
        this.guardianName = guardianName != null ? guardianName.trim() : null;
    }

    public String getGuardianPhone() {
        return guardianPhone;
    }

    public void setGuardianPhone(String guardianPhone) {
        this.guardianPhone = guardianPhone != null ? guardianPhone.trim() : null;
    }

    public String getInstructorBio() {
        return instructorBio;
    }

    public void setInstructorBio(String instructorBio) {
        this.instructorBio = instructorBio;
    }
}
