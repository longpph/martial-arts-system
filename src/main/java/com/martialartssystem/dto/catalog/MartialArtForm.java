package com.martialartssystem.dto.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MartialArtForm {

    @NotBlank(message = "Mã bộ môn không được để trống.")
    @Size(max = 30, message = "Mã bộ môn tối đa 30 ký tự.")
    private String code;

    @NotBlank(message = "Tên bộ môn không được để trống.")
    @Size(max = 100, message = "Tên bộ môn tối đa 100 ký tự.")
    private String name;

    private boolean hasBeltSystem = true;

    @Size(max = 2000, message = "Mô tả tối đa 2000 ký tự.")
    private String description;

    @Size(max = 500, message = "Đường dẫn ảnh tối đa 500 ký tự.")
    private String imageUrl;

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

    public boolean isHasBeltSystem() {
        return hasBeltSystem;
    }

    public void setHasBeltSystem(boolean hasBeltSystem) {
        this.hasBeltSystem = hasBeltSystem;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
