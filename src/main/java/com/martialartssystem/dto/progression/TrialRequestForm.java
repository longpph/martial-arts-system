package com.martialartssystem.dto.progression;

import com.martialartssystem.constant.AppConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class TrialRequestForm {

    @NotBlank(message = "Vui lòng nhập họ và tên.")
    @Size(min = 2, max = 120, message = "Họ và tên phải từ 2 đến 120 ký tự.")
    @Pattern(
            regexp = "^$|" + AppConstants.PERSON_NAME_REGEX,
            message = "Họ và tên chỉ được chứa chữ cái tiếng Việt và khoảng trắng, không chứa số hoặc ký tự đặc biệt."
    )
    private String fullName;

    @NotBlank(message = "Vui lòng nhập số điện thoại liên hệ.")
    @Pattern(
            regexp = "^$|" + AppConstants.VIETNAM_PHONE_REGEX,
            message = "Số điện thoại Việt Nam không đúng định dạng (VD: 0901234567 hoặc +84901234567)."
    )
    private String phone;

    @Size(max = 150, message = "Email tối đa 150 ký tự.")
    @Pattern(
            regexp = "^$|" + AppConstants.STRICT_EMAIL_REGEX,
            message = "Địa chỉ email không đúng định dạng hợp lệ (VD: ten@gmail.com)."
    )
    private String email;

    @NotNull(message = "Vui lòng chọn bộ môn võ muốn học thử.")
    private Long martialArtId;

    @Size(max = 300, message = "Ghi chú khung giờ mong muốn tối đa 300 ký tự.")
    private String preferredScheduleNote;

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : null;
    }

    public Long getMartialArtId() {
        return martialArtId;
    }

    public void setMartialArtId(Long martialArtId) {
        this.martialArtId = martialArtId;
    }

    public String getPreferredScheduleNote() {
        return preferredScheduleNote;
    }

    public void setPreferredScheduleNote(String preferredScheduleNote) {
        this.preferredScheduleNote = preferredScheduleNote;
    }
}
