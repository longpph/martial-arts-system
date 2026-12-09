package com.martialartssystem.dto.auth;

import com.martialartssystem.constant.AppConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Form DTO cho luồng đăng ký Học viên (/register) - chặn hoàn toàn mass assignment.
 */
public class RegisterForm {

    @NotBlank(message = "Họ và tên không được để trống.")
    @Size(min = 2, max = 120, message = "Họ và tên phải từ 2 đến 120 ký tự.")
    @Pattern(
            regexp = "^$|" + AppConstants.PERSON_NAME_REGEX,
            message = "Họ và tên chỉ được chứa chữ cái tiếng Việt và khoảng trắng, không chứa số hoặc ký tự đặc biệt."
    )
    private String fullName;

    @NotBlank(message = "Email không được để trống.")
    @Size(max = 150, message = "Email không được vượt quá 150 ký tự.")
    @Pattern(
            regexp = "^$|" + AppConstants.STRICT_EMAIL_REGEX,
            message = "Email không đúng định dạng hợp lệ (ví dụ: ten@gmail.com hoặc ten@lacviet.vn)."
    )
    private String email;

    @NotBlank(message = "Số điện thoại không được để trống.")
    @Pattern(
            regexp = "^$|" + AppConstants.VIETNAM_PHONE_REGEX,
            message = "Số điện thoại Việt Nam không hợp lệ (ví dụ: 0901234567 hoặc +84901234567)."
    )
    private String phone;

    @NotBlank(message = "Mật khẩu không được để trống.")
    @Pattern(
            regexp = "^\\s*$|" + AppConstants.STRONG_PASSWORD_REGEX,
            message = "Mật khẩu phải từ 8–100 ký tự, không chứa khoảng trắng, gồm ít nhất 1 chữ hoa, 1 chữ thường, 1 chữ số và 1 ký tự đặc biệt."
    )
    private String password;

    @NotBlank(message = "Vui lòng nhập lại mật khẩu xác nhận.")
    private String confirmPassword;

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

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
