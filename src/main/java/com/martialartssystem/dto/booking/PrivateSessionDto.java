package com.martialartssystem.dto.booking;

import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.PrivateSessionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record PrivateSessionDto(
        Long id,
        Long studentProfileId,
        String studentCode,
        String studentName,
        Long instructorProfileId,
        String instructorCode,
        String instructorName,
        Long martialArtId,
        String martialArtName,
        Long enrollmentId,
        String packageName,
        Long roomId,
        String roomName,
        LocalDate sessionDate,
        String dayOfWeekLabel,
        LocalTime startTime,
        LocalTime endTime,
        String timeRangeLabel,
        String goalNote,
        PrivateSessionStatus status,
        String cancelReason,
        String instructorFeedback,
        Long invoiceId,
        String invoiceCode,
        InvoiceStatus invoiceStatus,
        BigDecimal invoiceTotalAmount,
        LocalDateTime invoiceDueDate,
        boolean freeCancelEligible,
        boolean attendanceActionAllowed,
        boolean instructorStatusAdjustAllowed,
        boolean attendanceWindowExpired,
        boolean studentCancelAllowed,
        boolean instructorCancelAllowed,
        LocalDateTime createdAt
) {
}
