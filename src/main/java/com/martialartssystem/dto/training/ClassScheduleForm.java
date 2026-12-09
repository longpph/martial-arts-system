package com.martialartssystem.dto.training;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalTime;

public class ClassScheduleForm {

    @NotNull(message = "Vui lòng chọn thứ trong tuần.")
    @Min(value = 1, message = "Thứ hợp lệ từ 1 (Thứ 2) đến 7 (Chủ Nhật).")
    @Max(value = 7, message = "Thứ hợp lệ từ 1 (Thứ 2) đến 7 (Chủ Nhật).")
    private Integer dayOfWeek;

    @NotNull(message = "Vui lòng nhập giờ bắt đầu.")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @NotNull(message = "Vui lòng nhập giờ kết thúc.")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime endTime;

    private Long roomId;

    public Integer getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(Integer dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }
}
