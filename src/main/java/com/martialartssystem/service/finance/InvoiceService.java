package com.martialartssystem.service.finance;

import com.martialartssystem.dto.finance.InvoiceDetailDto;
import com.martialartssystem.dto.finance.InvoiceSummaryDto;
import com.martialartssystem.dto.finance.RefundEligibilityDto;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.finance.Invoice;
import com.martialartssystem.model.iam.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface InvoiceService {

    Invoice createForEnrollment(Enrollment enrollment, BigDecimal discountAmount, User issuedBy, String notes);

    Invoice createForPrivateSession(
            PrivateSession privateSession,
            BigDecimal amount,
            LocalDateTime dueDate,
            User issuedBy,
            String notes
    );

    List<InvoiceSummaryDto> findAllForStaff(InvoiceStatus status);

    List<InvoiceSummaryDto> findByStudentUserId(Long studentUserId);

    InvoiceDetailDto getDetailForStaff(Long invoiceId);

    InvoiceDetailDto getDetailForStudent(Long invoiceId, Long studentUserId);

    void cancelUnpaidInvoice(Long invoiceId, Long actorUserId, String reason);

    void refundPaidInvoice(Long invoiceId, Long adminUserId, String reason);

    RefundEligibilityDto evaluateRefundEligibility(Invoice invoice, boolean strictRequestRules);

    RefundEligibilityDto evaluateRefundEligibility(
            Invoice invoice,
            boolean strictRequestRules,
            boolean checkExistingOpenRequest
    );

    void executeRefundOnLockedInvoice(Invoice lockedInvoice, BigDecimal refundAmount, String reason);

    long countGroupEnrollmentAttendances(Enrollment enrollment);

    String buildTargetDescription(Invoice invoice);
}
