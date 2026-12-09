package com.martialartssystem.dto.finance;

import com.martialartssystem.enums.PaymentMethod;
import com.martialartssystem.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentRecordDto(
        Long id,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String transactionRef,
        LocalDateTime paidAt,
        String receivedByName,
        PaymentStatus status,
        String note,
        String proofImageUrl,
        LocalDateTime createdAt
) {
}
