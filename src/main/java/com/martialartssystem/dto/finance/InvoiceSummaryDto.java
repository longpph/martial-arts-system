package com.martialartssystem.dto.finance;

import com.martialartssystem.enums.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InvoiceSummaryDto(
        Long id,
        String invoiceCode,
        Long studentProfileId,
        String studentCode,
        String studentName,
        Long enrollmentId,
        String targetDescription,
        BigDecimal subtotalAmount,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        InvoiceStatus status,
        LocalDateTime dueDate,
        LocalDateTime createdAt
) {
}
