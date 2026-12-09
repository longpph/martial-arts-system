package com.martialartssystem.dto.finance;

import com.martialartssystem.enums.PaymentMethod;
import com.martialartssystem.enums.RefundRequestStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RefundRequestDto(
        Long id,
        String requestCode,
        Long invoiceId,
        String invoiceCode,
        String studentCode,
        String studentName,
        String studentEmail,
        String targetDescription,
        BigDecimal invoiceTotalAmount,
        BigDecimal refundAmount,
        BigDecimal retainedFeeAmount,
        PaymentMethod refundMethod,
        String bankAccountInfo,
        String reason,
        RefundRequestStatus status,
        String requestedByName,
        LocalDateTime createdAt,
        String reviewedByName,
        LocalDateTime reviewedAt,
        String reviewNote,
        String usageContext
) {
}
