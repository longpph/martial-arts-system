package com.martialartssystem.dto.iam;

import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.StaffPosition;
import com.martialartssystem.enums.UserStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

public class AdminUserUpdateForm {

    @NotNull(message = "Trạng thái tài khoản không được để trống.")
    private UserStatus status = UserStatus.ACTIVE;

    @NotEmpty(message = "Tài khoản phải có ít nhất 1 vai trò.")
    private Set<RoleCode> roleCodes = new HashSet<>();

    private StaffPosition staffPosition = StaffPosition.RECEPTIONIST;

    @Size(max = 50, message = "Ca làm việc tối đa 50 ký tự.")
    private String workShift;

    @Min(value = 0, message = "Số năm kinh nghiệm không được âm.")
    private Integer yearsOfExperience = 0;

    @DecimalMin(value = "0.00", message = "Đơn giá kèm 1-1 không được âm.")
    private BigDecimal privateHourlyRate;

    private boolean acceptingPrivate = true;

    @Size(max = 2000, message = "Tiểu sử HLV tối đa 2000 ký tự.")
    private String instructorBio;

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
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

    public String getWorkShift() {
        return workShift;
    }

    public void setWorkShift(String workShift) {
        this.workShift = workShift;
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

    public boolean isAcceptingPrivate() {
        return acceptingPrivate;
    }

    public void setAcceptingPrivate(boolean acceptingPrivate) {
        this.acceptingPrivate = acceptingPrivate;
    }

    public String getInstructorBio() {
        return instructorBio;
    }

    public void setInstructorBio(String instructorBio) {
        this.instructorBio = instructorBio;
    }
}
