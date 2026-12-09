package com.martialartssystem.dto.finance;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ClassTransferForm {

    @NotNull(message = "Vui lòng chọn lớp học đích cần chuyển sang.")
    private Long targetClassId;

    @Size(max = 300, message = "Lý do chuyển lớp tối đa 300 ký tự.")
    private String reason;

    public Long getTargetClassId() {
        return targetClassId;
    }

    public void setTargetClassId(Long targetClassId) {
        this.targetClassId = targetClassId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
