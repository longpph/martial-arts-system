package com.martialartssystem.dto.catalog;

import com.martialartssystem.enums.RoomStatus;
import com.martialartssystem.enums.RoomType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TrainingRoomForm {

    @NotBlank(message = "Mã phòng không được để trống.")
    @Size(max = 30, message = "Mã phòng tối đa 30 ký tự.")
    private String code;

    @NotBlank(message = "Tên phòng không được để trống.")
    @Size(max = 100, message = "Tên phòng tối đa 100 ký tự.")
    private String name;

    @NotNull(message = "Vui lòng chọn loại phòng tập.")
    private RoomType roomType = RoomType.TATAMI;

    @NotNull(message = "Sức chứa tối đa không được để trống.")
    @Min(value = 1, message = "Sức chứa tối đa phải từ 1 trở lên.")
    private Integer maxCapacity = 20;

    @Size(max = 500, message = "Ghi chú trang thiết bị tối đa 500 ký tự.")
    private String equipmentNotes;

    @NotNull(message = "Vui lòng chọn trạng thái phòng.")
    private RoomStatus status = RoomStatus.ACTIVE;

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

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public Integer getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(Integer maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public String getEquipmentNotes() {
        return equipmentNotes;
    }

    public void setEquipmentNotes(String equipmentNotes) {
        this.equipmentNotes = equipmentNotes;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }
}
