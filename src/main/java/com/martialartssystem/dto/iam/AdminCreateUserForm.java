package com.martialartssystem.dto.iam;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.StaffPosition;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

public class AdminCreateUserForm {

    @NotBlank(message = "Họ và tên không được để trống.")
    @Size(min = 2, max = 120, message = "Họ và tên phải từ 2 đến 120 ký tự.")
    @Pattern(
            regexp = "^$|" + AppConstants.PERSON_NAME_REGEX,
            message = "Họ và tên chỉ được chứa chữ cái tiếng Việt và khoảng trắng, không chứa số hoặc ký tự đặc biệt."
    )
    private String fullName;

    @NotBlank(message = "Email không được để trống.")
    @Size(max = 150, message = "Email tối đa 150 ký tự.")
    @Pattern(
            regexp = "^$|" + AppConstants.STRICT_EMAIL_REGEX,
            message = "Email không đúng định dạng hợp lệ (ví dụ: ten@gmail.com hoặc ten@lacviet.vn)."
    )
    private String email;

    @Pattern(
            regexp = "^$|" + AppConstants.VIETNAM_PHONE_REGEX,
            message = "Số điện thoại Việt Nam không hợp lệ (ví dụ: 0901234567 hoặc +84901234567)."
    )
    private String phone;

    @NotBlank(message = "Mật khẩu khởi tạo không được để trống.")
    @Pattern(
            regexp = "^\\s*$|" + AppConstants.STRONG_PASSWORD_REGEX,
            message = "Mật khẩu phải từ 8–100 ký tự, không chứa khoảng trắng, gồm ít nhất 1 chữ hoa, 1 chữ thường, 1 chữ số và 1 ký tự đặc biệt."
    )
    private String password;

    @NotEmpty(message = "Phải chọn ít nhất 1 vai trò cho tài khoản.")
    private Set<RoleCode> roleCodes = new HashSet<>();

    private StaffPosition staffPosition = StaffPosition.RECEPTIONIST;

    @Min(value = 0, message = "Số năm kinh nghiệm không được âm.")
    private Integer yearsOfExperience = 0;

    @DecimalMin(value = "0.00", message = "Đơn giá kèm 1-1 không được âm.")
    private BigDecimal privateHourlyRate;

    @Size(max = 2000, message = "Tiểu sử HLV tối đa 2000 ký tự.")
    private String instructorBio;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName != null ? fullName.trim() : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : null;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone.trim() : null;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Set<RoleCode> getRoleCodes() {
        return roleCodes;
    }

    public void setRoleCodes(Set<RoleCode> roleCodes) {
        this.roleCodes = roleCodes;
    }

    public StaffPosition getStaffPosition() {
        return staffPosition;
    }

    public void setStaffPosition(StaffPosition staffPosition) {
        this.staffPosition = staffPosition;
    }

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

    public String getInstructorBio() {
        return instructorBio;
    }

    public void setInstructorBio(String instructorBio) {
        this.instructorBio = instructorBio;
    }
}
