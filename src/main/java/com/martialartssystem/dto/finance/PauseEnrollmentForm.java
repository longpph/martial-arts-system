package com.martialartssystem.dto.finance;

import com.martialartssystem.constant.AppConstants;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class PauseEnrollmentForm {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate pauseStartDate;

    @NotNull(message = "Vui lòng nhập số ngày bảo lưu.")
    @Min(value = AppConstants.MIN_PAUSE_DAYS, message = "Số ngày bảo lưu tối thiểu là 7 ngày.")
    @Max(value = AppConstants.MAX_PAUSE_DAYS, message = "Số ngày bảo lưu tối đa là 30 ngày.")
    private Integer pauseDays = 7;

    public LocalDate getPauseStartDate() {
        return pauseStartDate;
    }

    public void setPauseStartDate(LocalDate pauseStartDate) {
        this.pauseStartDate = pauseStartDate;
    }

    public Integer getPauseDays() {
        return pauseDays;
    }

    public void setPauseDays(Integer pauseDays) {
        this.pauseDays = pauseDays;
    }
}
