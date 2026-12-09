package com.martialartssystem.dto.catalog;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class BeltRankForm {

    @NotNull(message = "Vui lòng chọn bộ môn võ.")
    private Long martialArtId;

    @NotBlank(message = "Tên cấp đai không được để trống.")
    @Size(max = 100, message = "Tên cấp đai tối đa 100 ký tự.")
    private String name;

    @Pattern(regexp = "^$|^#[0-9A-Fa-f]{6}$", message = "Mã màu phải theo định dạng hex 6 ký tự (ví dụ: #EAB308).")
    private String colorHex = "#F8FAFC";

    @NotNull(message = "Thứ tự cấp bậc không được để trống.")
    @Min(value = 1, message = "Thứ tự cấp bậc phải từ 1 trở lên.")
    private Integer levelOrder = 1;

    @NotNull(message = "Số buổi tối thiểu không được để trống.")
    @Min(value = 0, message = "Số buổi tối thiểu không được âm.")
    private Integer minSessionsRequired = 0;

    @NotNull(message = "Số tháng tối thiểu không được để trống.")
    @Min(value = 0, message = "Số tháng tối thiểu không được âm.")
    private Integer minMonthsRequired = 0;

    @Size(max = 500, message = "Mô tả tối đa 500 ký tự.")
    private String description;

    public Long getMartialArtId() {
        return martialArtId;
    }

    public void setMartialArtId(Long martialArtId) {
        this.martialArtId = martialArtId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public Integer getLevelOrder() {
        return levelOrder;
    }

    public void setLevelOrder(Integer levelOrder) {
        this.levelOrder = levelOrder;
    }

    public Integer getMinSessionsRequired() {
        return minSessionsRequired;
    }

    public void setMinSessionsRequired(Integer minSessionsRequired) {
        this.minSessionsRequired = minSessionsRequired;
    }

    public Integer getMinMonthsRequired() {
        return minMonthsRequired;
    }

    public void setMinMonthsRequired(Integer minMonthsRequired) {
        this.minMonthsRequired = minMonthsRequired;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
