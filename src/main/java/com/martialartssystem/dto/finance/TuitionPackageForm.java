package com.martialartssystem.dto.finance;

import com.martialartssystem.enums.PackageType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class TuitionPackageForm {

    @NotBlank(message = "Mã gói học không được để trống.")
    @Size(max = 30, message = "Mã gói học tối đa 30 ký tự.")
    private String code;

    @NotBlank(message = "Tên gói học không được để trống.")
    @Size(max = 150, message = "Tên gói học tối đa 150 ký tự.")
    private String name;

    private Long martialArtId;

    @NotNull(message = "Vui lòng chọn loại gói học.")
    private PackageType packageType = PackageType.GROUP_MONTHLY;

    @Min(value = 1, message = "Thời hạn phải lớn hơn 0 ngày.")
    private Integer durationDays;

    @Min(value = 1, message = "Số buổi phải lớn hơn 0.")
    private Integer totalSessions;

    @NotNull(message = "Học phí không được để trống.")
    @DecimalMin(value = "0.00", message = "Học phí không được âm.")
    private BigDecimal price = BigDecimal.ZERO;

    @Size(max = 2000, message = "Mô tả tối đa 2000 ký tự.")
    private String description;

    private boolean active = true;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getMartialArtId() {
        return martialArtId;
    }

    public void setMartialArtId(Long martialArtId) {
        this.martialArtId = martialArtId;
    }

    public PackageType getPackageType() {
        return packageType;
    }

    public void setPackageType(PackageType packageType) {
        this.packageType = packageType;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
    }

    public Integer getTotalSessions() {
        return totalSessions;
    }

    public void setTotalSessions(Integer totalSessions) {
        this.totalSessions = totalSessions;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
