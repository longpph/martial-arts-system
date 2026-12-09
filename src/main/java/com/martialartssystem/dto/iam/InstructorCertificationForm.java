package com.martialartssystem.dto.iam;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class InstructorCertificationForm {

    private Long martialArtId;

    @NotBlank(message = "Tên chứng chỉ không được để trống.")
    @Size(max = 200, message = "Tên chứng chỉ tối đa 200 ký tự.")
    private String title;

    @NotBlank(message = "Đơn vị cấp không được để trống.")
    @Size(max = 150, message = "Đơn vị cấp tối đa 150 ký tự.")
    private String issuingOrganization;

    @Size(max = 80, message = "Mã chứng chỉ tối đa 80 ký tự.")
    private String certificateCode;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate issuedDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expiryDate;

    public Long getMartialArtId() {
        return martialArtId;
    }

    public void setMartialArtId(Long martialArtId) {
        this.martialArtId = martialArtId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIssuingOrganization() {
        return issuingOrganization;
    }

    public void setIssuingOrganization(String issuingOrganization) {
        this.issuingOrganization = issuingOrganization;
    }

    public String getCertificateCode() {
        return certificateCode;
    }

    public void setCertificateCode(String certificateCode) {
        this.certificateCode = certificateCode;
    }

    public LocalDate getIssuedDate() {
        return issuedDate;
    }

    public void setIssuedDate(LocalDate issuedDate) {
        this.issuedDate = issuedDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
}
