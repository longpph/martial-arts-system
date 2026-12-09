package com.martialartssystem.dto.finance;

import com.martialartssystem.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RefundRequestForm {

    @NotNull(message = "Vui lòng chọn phương thức nhận hoàn tiền.")
    private PaymentMethod refundMethod = PaymentMethod.BANK_TRANSFER;

    @Size(max = 255, message = "Thông tin tài khoản ngân hàng không được vượt quá 255 ký tự.")
    private String bankAccountInfo;

    @NotBlank(message = "Vui lòng nhập lý do yêu cầu hoàn tiền.")
    @Size(max = 500, message = "Lý do hoàn tiền không được vượt quá 500 ký tự.")
    private String reason;

    public PaymentMethod getRefundMethod() {
        return refundMethod;
    }

    public void setRefundMethod(PaymentMethod refundMethod) {
        this.refundMethod = refundMethod;
    }

    public String getBankAccountInfo() {
        return bankAccountInfo;
    }

    public void setBankAccountInfo(String bankAccountInfo) {
        this.bankAccountInfo = bankAccountInfo != null ? bankAccountInfo.trim() : null;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason != null ? reason.trim() : null;
    }
}
