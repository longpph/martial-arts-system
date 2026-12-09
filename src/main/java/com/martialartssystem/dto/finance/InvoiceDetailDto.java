package com.martialartssystem.dto.finance;

import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.PaymentStatus;
import com.martialartssystem.enums.RefundRequestStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record InvoiceDetailDto(
        Long id,
        String invoiceCode,
        Long studentProfileId,
        String studentCode,
        String studentName,
        String studentEmail,
        Long enrollmentId,
        Long privateSessionId,
        String targetDescription,
        String packageName,
        String martialClassName,
        BigDecimal subtotalAmount,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        InvoiceStatus status,
        LocalDateTime dueDate,
        String issuedByName,
        String notes,
        LocalDateTime createdAt,
        List<PaymentRecordDto> payments,
        RefundEligibilityDto refundEligibility,
        List<RefundRequestDto> refundRequests
) {
    public PaymentRecordDto latestPendingPayment() {
        if (payments == null || payments.isEmpty()) {
            return null;
        }
        return payments.stream()
                .filter(p -> p.status() == PaymentStatus.PENDING)
                .findFirst()
                .orElse(null);
    }

    public RefundRequestDto latestPendingRefundRequest() {
        if (refundRequests == null || refundRequests.isEmpty()) {
            return null;
        }
        return refundRequests.stream()
                .filter(r -> r.status() == RefundRequestStatus.PENDING)
                .findFirst()
                .orElse(null);
    }

    public RefundRequestDto latestRefundRequest() {
        if (refundRequests == null || refundRequests.isEmpty()) {
            return null;
        }
        return refundRequests.get(0);
    }

    public String suggestedTransferNote() {
        return studentName + " thanh toán học phí " + invoiceCode;
    }
}
