package com.martialartssystem.service.finance.impl;

import com.martialartssystem.dto.finance.RefundEligibilityDto;
import com.martialartssystem.dto.finance.RefundRequestDto;
import com.martialartssystem.dto.finance.RefundRequestForm;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.PaymentMethod;
import com.martialartssystem.enums.RefundRequestStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.finance.Invoice;
import com.martialartssystem.model.finance.RefundRequest;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.repository.finance.InvoiceRepository;
import com.martialartssystem.repository.finance.RefundRequestRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.service.finance.InvoiceService;
import com.martialartssystem.service.finance.RefundService;
import com.martialartssystem.util.CodeGeneratorUtil;
import com.martialartssystem.util.DateTimeUtil;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class RefundServiceImpl implements RefundService {

    private static final Set<PaymentMethod> SUPPORTED_REFUND_METHODS =
            EnumSet.of(PaymentMethod.CASH, PaymentMethod.BANK_TRANSFER);

    private final RefundRequestRepository refundRequestRepository;
    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;
    private final InvoiceService invoiceService;

    public RefundServiceImpl(
            RefundRequestRepository refundRequestRepository,
            InvoiceRepository invoiceRepository,
            UserRepository userRepository,
            InvoiceService invoiceService
    ) {
        this.refundRequestRepository = refundRequestRepository;
        this.invoiceRepository = invoiceRepository;
        this.userRepository = userRepository;
        this.invoiceService = invoiceService;
    }

    @Override
    @Transactional
    public Long createRefundRequest(Long invoiceId, RefundRequestForm form, Long actorUserId, boolean staffOperation) {
        User actorUser = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản người yêu cầu."));

        Invoice lockedInvoice = invoiceRepository.findByIdForUpdate(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn mã #" + invoiceId + "."));
        Invoice detailedInvoice = invoiceRepository.findByIdWithDetails(invoiceId).orElse(lockedInvoice);

        if (!staffOperation && !detailedInvoice.getStudentProfile().getUser().getId().equals(actorUserId)) {
            throw new AccessDeniedException("Bạn không có quyền gửi yêu cầu hoàn tiền cho hóa đơn của học viên khác.");
        }

        if (refundRequestRepository.existsByInvoiceIdAndStatusIn(
                invoiceId, EnumSet.of(RefundRequestStatus.PENDING, RefundRequestStatus.APPROVED))) {
            throw new BusinessRuleException(
                    "REFUND_REQUEST_ALREADY_EXISTS",
                    "Hóa đơn này đã có yêu cầu hoàn tiền đang chờ duyệt hoặc đã được xử lý."
            );
        }

        RefundEligibilityDto eligibility = invoiceService.evaluateRefundEligibility(detailedInvoice, true);
        if (!eligibility.eligible()) {
            throw new BusinessRuleException(
                    resolveErrorCodeFromKey(eligibility.messageKey()),
                    eligibility.fallbackMessage(),
                    eligibility.messageArgs()
            );
        }

        PaymentMethod method = form.getRefundMethod();
        if (method == null || !SUPPORTED_REFUND_METHODS.contains(method)) {
            throw new BusinessRuleException(
                    "INVALID_REFUND_METHOD",
                    "Phương thức hoàn tiền chỉ hỗ trợ Tiền mặt tại quầy hoặc Chuyển khoản ngân hàng."
            );
        }
        String cleanBankInfo = trimToNull(form.getBankAccountInfo());
        if (method == PaymentMethod.BANK_TRANSFER && cleanBankInfo == null) {
            throw new BusinessRuleException(
                    "MISSING_BANK_ACCOUNT_INFO",
                    "Vui lòng nhập tên ngân hàng, số tài khoản và tên chủ tài khoản nhận hoàn tiền."
            );
        }
        String cleanReason = trimToNull(form.getReason());
        if (cleanReason == null) {
            throw new BusinessRuleException(
                    "MISSING_REFUND_REASON",
                    "Vui lòng nhập lý do yêu cầu hoàn tiền."
            );
        }

        RefundRequest request = new RefundRequest(
                generateUniqueRefundCode(),
                lockedInvoice,
                actorUser,
                method,
                truncate(cleanReason, 500),
                eligibility.refundableAmount()
        );
        request.setBankAccountInfo(method == PaymentMethod.BANK_TRANSFER ? truncate(cleanBankInfo, 255) : null);
        request.setStatus(RefundRequestStatus.PENDING);
        return refundRequestRepository.save(request).getId();
    }

    @Override
    @Transactional
    public void cancelRefundRequest(Long refundRequestId, Long studentUserId) {
        RefundRequest locked = refundRequestRepository.findByIdForUpdate(refundRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu hoàn tiền mã #" + refundRequestId + "."));
        RefundRequest detailed = refundRequestRepository.findByIdWithDetails(refundRequestId).orElse(locked);

        if (!detailed.getInvoice().getStudentProfile().getUser().getId().equals(studentUserId)) {
            throw new AccessDeniedException("Bạn không có quyền hủy yêu cầu hoàn tiền của học viên khác.");
        }
        if (locked.getStatus() != RefundRequestStatus.PENDING) {
            throw new BusinessRuleException(
                    "REFUND_REQUEST_NOT_PENDING",
                    "Chỉ có thể hủy yêu cầu hoàn tiền đang ở trạng thái Chờ duyệt."
            );
        }

        locked.setStatus(RefundRequestStatus.CANCELLED);
        locked.setReviewNote("Học viên chủ động hủy yêu cầu hoàn tiền");
        refundRequestRepository.save(locked);
    }

    @Override
    @Transactional
    public void approveRefundRequest(Long refundRequestId, Long adminUserId, String reviewNote) {
        User adminUser = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản Quản trị viên."));

        RefundRequest lockedRequest = refundRequestRepository.findByIdForUpdate(refundRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu hoàn tiền mã #" + refundRequestId + "."));
        if (lockedRequest.getStatus() != RefundRequestStatus.PENDING) {
            throw new BusinessRuleException(
                    "REFUND_REQUEST_NOT_PENDING",
                    "Chỉ được phê duyệt yêu cầu hoàn tiền đang ở trạng thái Chờ duyệt."
            );
        }

        Invoice lockedInvoice = invoiceRepository.findByIdForUpdate(lockedRequest.getInvoice().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn liên kết."));
        Invoice detailedInvoice = invoiceRepository.findByIdWithDetails(lockedInvoice.getId()).orElse(lockedInvoice);

        // Tính lại số tiền hoàn tại thời điểm Admin duyệt (vd: gói 1-1 có thể vừa dùng thêm buổi khi chờ duyệt)
        RefundEligibilityDto currentEligibility = invoiceService.evaluateRefundEligibility(detailedInvoice, false, false);
        if (!currentEligibility.eligible()) {
            throw new BusinessRuleException(
                    "REFUND_NO_LONGER_ELIGIBLE",
                    currentEligibility.fallbackMessage(),
                    currentEligibility.messageArgs()
            );
        }

        BigDecimal finalRefundAmount = currentEligibility.refundableAmount();
        String cleanNote = trimToNull(reviewNote);
        String effectiveAuditReason = cleanNote != null ? cleanNote : lockedRequest.getReason();

        lockedRequest.setStatus(RefundRequestStatus.APPROVED);
        lockedRequest.setRefundAmount(finalRefundAmount);
        lockedRequest.setReviewedByUser(adminUser);
        lockedRequest.setReviewedAt(LocalDateTime.now());
        lockedRequest.setReviewNote(truncate(cleanNote != null ? cleanNote : "Đã phê duyệt hoàn tiền", 500));
        refundRequestRepository.save(lockedRequest);

        invoiceService.executeRefundOnLockedInvoice(lockedInvoice, finalRefundAmount, effectiveAuditReason);
    }

    @Override
    @Transactional
    public void rejectRefundRequest(Long refundRequestId, Long adminUserId, String reviewNote) {
        String cleanNote = trimToNull(reviewNote);
        if (cleanNote == null) {
            throw new BusinessRuleException(
                    "MISSING_REVIEW_NOTE",
                    "Vui lòng nhập lý do từ chối yêu cầu hoàn tiền."
            );
        }

        User adminUser = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản Quản trị viên."));

        RefundRequest lockedRequest = refundRequestRepository.findByIdForUpdate(refundRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu hoàn tiền mã #" + refundRequestId + "."));
        if (lockedRequest.getStatus() != RefundRequestStatus.PENDING) {
            throw new BusinessRuleException(
                    "REFUND_REQUEST_NOT_PENDING",
                    "Chỉ được từ chối yêu cầu hoàn tiền đang ở trạng thái Chờ duyệt."
            );
        }

        lockedRequest.setStatus(RefundRequestStatus.REJECTED);
        lockedRequest.setReviewedByUser(adminUser);
        lockedRequest.setReviewedAt(LocalDateTime.now());
        lockedRequest.setReviewNote(truncate(cleanNote, 500));
        refundRequestRepository.save(lockedRequest);
    }

    @Override
    public List<RefundRequestDto> findAllForAdmin(RefundRequestStatus status) {
        return refundRequestRepository.findAllWithDetails().stream()
                .filter(rr -> status == null || rr.getStatus() == status)
                .map(this::toAdminDto)
                .toList();
    }

    private RefundRequestDto toAdminDto(RefundRequest rr) {
        Invoice inv = rr.getInvoice();
        BigDecimal retainedFee = inv.getTotalAmount().subtract(rr.getRefundAmount());
        return new RefundRequestDto(
                rr.getId(),
                rr.getRequestCode(),
                inv.getId(),
                inv.getInvoiceCode(),
                inv.getStudentProfile().getStudentCode(),
                inv.getStudentProfile().getUser().getFullName(),
                inv.getStudentProfile().getUser().getEmail(),
                invoiceService.buildTargetDescription(inv),
                inv.getTotalAmount(),
                rr.getRefundAmount(),
                retainedFee.compareTo(BigDecimal.ZERO) > 0 ? retainedFee : BigDecimal.ZERO,
                rr.getRefundMethod(),
                rr.getBankAccountInfo(),
                rr.getReason(),
                rr.getStatus(),
                rr.getRequestedByUser().getFullName(),
                rr.getCreatedAt(),
                rr.getReviewedByUser() != null ? rr.getReviewedByUser().getFullName() : null,
                rr.getReviewedAt(),
                rr.getReviewNote(),
                buildUsageContext(inv)
        );
    }

    private String buildUsageContext(Invoice inv) {
        if (inv.getEnrollment() != null) {
            Enrollment e = inv.getEnrollment();
            if (e.getTuitionPackage().getPackageType() == PackageType.PRIVATE_1ON1) {
                return "Gói 1-1 (" + e.getStatus().getDisplayName() + ") · Còn "
                        + (e.getRemainingSessions() != null ? e.getRemainingSessions() : 0)
                        + "/" + (e.getTotalSessions() != null ? e.getTotalSessions() : 0) + " buổi";
            }
            long attCount = invoiceService.countGroupEnrollmentAttendances(e);
            String createdStr = inv.getCreatedAt() != null
                    ? DateTimeUtil.formatDate(inv.getCreatedAt().toLocalDate())
                    : "—";
            return "Lớp nhóm (" + e.getStatus().getDisplayName() + ") · Điểm danh: "
                    + attCount + " buổi · Lập HĐ: " + createdStr;
        }
        if (inv.getPrivateSession() != null) {
            PrivateSession ps = inv.getPrivateSession();
            return "Buổi lẻ 1-1: " + ps.getStatus().getDisplayName();
        }
        return "—";
    }

    private String resolveErrorCodeFromKey(String messageKey) {
        if (messageKey == null || messageKey.isBlank()) {
            return "REFUND_NOT_ELIGIBLE";
        }
        return messageKey.startsWith("error.") ? messageKey.substring("error.".length()) : messageKey;
    }

    private String generateUniqueRefundCode() {
        long seq = refundRequestRepository.count() + 1;
        String code = CodeGeneratorUtil.generateRefundCode(seq);
        while (refundRequestRepository.existsByRequestCode(code)) {
            seq++;
            code = CodeGeneratorUtil.generateRefundCode(seq);
        }
        return code;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String truncate(String value, int maxLen) {
        if (value == null || value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, maxLen);
    }
}
