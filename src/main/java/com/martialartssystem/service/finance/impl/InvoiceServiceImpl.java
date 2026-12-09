package com.martialartssystem.service.finance.impl;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.dto.finance.InvoiceDetailDto;
import com.martialartssystem.dto.finance.InvoiceSummaryDto;
import com.martialartssystem.dto.finance.PaymentRecordDto;
import com.martialartssystem.dto.finance.RefundEligibilityDto;
import com.martialartssystem.dto.finance.RefundRequestDto;
import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.PaymentMethod;
import com.martialartssystem.enums.PaymentStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.RefundRequestStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.finance.Invoice;
import com.martialartssystem.model.finance.Payment;
import com.martialartssystem.model.finance.RefundRequest;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.progression.BeltPromotion;
import com.martialartssystem.model.training.ClassTransfer;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.finance.InvoiceRepository;
import com.martialartssystem.repository.finance.PaymentRepository;
import com.martialartssystem.repository.finance.RefundRequestRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.progression.BeltPromotionRepository;
import com.martialartssystem.repository.training.AttendanceRepository;
import com.martialartssystem.repository.training.ClassTransferRepository;
import com.martialartssystem.service.finance.InvoiceService;
import com.martialartssystem.util.CodeGeneratorUtil;
import com.martialartssystem.util.DateTimeUtil;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class InvoiceServiceImpl implements InvoiceService {

    private static final int DEFAULT_ENROLLMENT_INVOICE_DUE_DAYS = 3;
    private static final int REFUND_FEE_PERCENT = 30;
    private static final String LATE_CANCEL_MARKER = "Hủy sát giờ";

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final RefundRequestRepository refundRequestRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PrivateSessionRepository privateSessionRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final BeltPromotionRepository beltPromotionRepository;
    private final AttendanceRepository attendanceRepository;
    private final ClassTransferRepository classTransferRepository;
    private final UserRepository userRepository;

    public InvoiceServiceImpl(
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            RefundRequestRepository refundRequestRepository,
            EnrollmentRepository enrollmentRepository,
            PrivateSessionRepository privateSessionRepository,
            StudentProfileRepository studentProfileRepository,
            BeltPromotionRepository beltPromotionRepository,
            AttendanceRepository attendanceRepository,
            ClassTransferRepository classTransferRepository,
            UserRepository userRepository
    ) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.refundRequestRepository = refundRequestRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.privateSessionRepository = privateSessionRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.beltPromotionRepository = beltPromotionRepository;
        this.attendanceRepository = attendanceRepository;
        this.classTransferRepository = classTransferRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public Invoice createForEnrollment(Enrollment enrollment, BigDecimal discountAmount, User issuedBy, String notes) {
        BigDecimal subtotal = enrollment.getTuitionPackage().getPrice();
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        if (discount.compareTo(BigDecimal.ZERO) < 0 || discount.compareTo(subtotal) > 0) {
            throw new BusinessRuleException(
                    "INVALID_DISCOUNT",
                    "Số tiền giảm giá phải nằm trong khoảng từ 0 đến giá gói học phí."
            );
        }
        BigDecimal total = subtotal.subtract(discount);

        Invoice invoice = new Invoice(
                generateUniqueInvoiceCode(),
                enrollment.getStudentProfile(),
                subtotal,
                discount,
                total,
                LocalDateTime.now().plusDays(DEFAULT_ENROLLMENT_INVOICE_DUE_DAYS)
        );
        // BR-014 XOR: hóa đơn ghi danh gắn enrollment != null và privateSession = null
        invoice.setEnrollment(enrollment);
        invoice.setPrivateSession(null);
        invoice.setIssuedByUser(issuedBy);
        invoice.setNotes(trimToNull(notes));
        invoice.setStatus(InvoiceStatus.UNPAID);

        return invoiceRepository.save(invoice);
    }

    @Override
    @Transactional
    public Invoice createForPrivateSession(
            PrivateSession privateSession,
            BigDecimal amount,
            LocalDateTime dueDate,
            User issuedBy,
            String notes
    ) {
        if (privateSession == null) {
            throw new BusinessRuleException("MISSING_PRIVATE_SESSION", "Thiếu thông tin buổi kèm riêng 1-1 để lập hóa đơn.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("INVALID_AMOUNT", "Số tiền hóa đơn buổi kèm riêng phải lớn hơn hoặc bằng 0.");
        }
        if (dueDate == null) {
            throw new BusinessRuleException("MISSING_DUE_DATE", "Hạn thanh toán hóa đơn không được để trống.");
        }
        if (invoiceRepository.findByPrivateSessionId(privateSession.getId()).isPresent()) {
            throw new BusinessRuleException(
                    "PRIVATE_SESSION_INVOICE_EXISTS",
                    "Buổi kèm riêng 1-1 này đã được xuất hóa đơn trước đó."
            );
        }

        Invoice invoice = new Invoice(
                generateUniqueInvoiceCode(),
                privateSession.getStudentProfile(),
                amount,
                BigDecimal.ZERO,
                amount,
                dueDate
        );
        // BR-014 XOR: hóa đơn đặt lẻ 1-1 gắn privateSession != null và enrollment = null
        invoice.setEnrollment(null);
        invoice.setPrivateSession(privateSession);
        invoice.setIssuedByUser(issuedBy);
        invoice.setNotes(trimToNull(notes));
        invoice.setStatus(InvoiceStatus.UNPAID);

        return invoiceRepository.save(invoice);
    }

    @Override
    public List<InvoiceSummaryDto> findAllForStaff(InvoiceStatus status) {
        return invoiceRepository.findAllWithDetails().stream()
                .filter(inv -> status == null || inv.getStatus() == status)
                .map(this::toSummaryDto)
                .toList();
    }

    @Override
    public List<InvoiceSummaryDto> findByStudentUserId(Long studentUserId) {
        StudentProfile student = studentProfileRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ học viên của tài khoản hiện tại."));
        return invoiceRepository.findByStudentProfileIdWithDetails(student.getId()).stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Override
    public InvoiceDetailDto getDetailForStaff(Long invoiceId) {
        Invoice invoice = invoiceRepository.findByIdWithDetails(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn mã #" + invoiceId + "."));
        return toDetailDto(invoice);
    }

    @Override
    public InvoiceDetailDto getDetailForStudent(Long invoiceId, Long studentUserId) {
        Invoice invoice = invoiceRepository.findByIdWithDetails(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn mã #" + invoiceId + "."));
        if (!invoice.getStudentProfile().getUser().getId().equals(studentUserId)) {
            throw new AccessDeniedException("Bạn không có quyền xem hóa đơn của học viên khác.");
        }
        return toDetailDto(invoice);
    }

    @Override
    @Transactional
    public void cancelUnpaidInvoice(Long invoiceId, Long actorUserId, String reason) {
        Invoice locked = invoiceRepository.findByIdForUpdate(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn mã #" + invoiceId + "."));
        if (locked.getStatus() != InvoiceStatus.UNPAID) {
            throw new BusinessRuleException("INVOICE_NOT_UNPAID", "Chỉ được hủy hóa đơn đang ở trạng thái Chưa thanh toán.");
        }
        locked.setStatus(InvoiceStatus.CANCELLED);
        String cleanReason = trimToNull(reason);
        if (cleanReason != null) {
            locked.setNotes(cleanReason);
        }
        invoiceRepository.save(locked);

        List<Payment> pendingPayments = paymentRepository
                .findByInvoiceIdAndStatusOrderByCreatedAtDescIdDesc(locked.getId(), PaymentStatus.PENDING);
        for (Payment pending : pendingPayments) {
            pending.setStatus(PaymentStatus.FAILED);
            pending.setNote(cleanReason != null ? "Hóa đơn đã hủy: " + cleanReason : "Hóa đơn đã bị hủy");
        }
        if (!pendingPayments.isEmpty()) {
            paymentRepository.saveAll(pendingPayments);
        }

        if (locked.getEnrollment() != null && locked.getEnrollment().getStatus() == EnrollmentStatus.PENDING_PAYMENT) {
            Enrollment enrollment = locked.getEnrollment();
            enrollment.setStatus(EnrollmentStatus.CANCELLED);
            enrollmentRepository.save(enrollment);
        }

        if (locked.getPrivateSession() != null
                && locked.getPrivateSession().getStatus() == PrivateSessionStatus.AWAITING_PAYMENT) {
            PrivateSession ps = locked.getPrivateSession();
            ps.setStatus(PrivateSessionStatus.CANCELLED_BY_STUDENT);
            ps.setCancelReason(cleanReason != null ? cleanReason : "Hủy hóa đơn đặt lẻ 1-1 chưa thanh toán");
            privateSessionRepository.save(ps);
        }
    }

    @Override
    @Transactional
    public void refundPaidInvoice(Long invoiceId, Long adminUserId, String reason) {
        String cleanReason = trimToNull(reason);
        if (cleanReason == null) {
            throw new BusinessRuleException("MISSING_REFUND_REASON", "Vui lòng nhập lý do duyệt hoàn tiền.");
        }
        User adminUser = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản Quản trị viên."));

        Invoice locked = invoiceRepository.findByIdForUpdate(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn mã #" + invoiceId + "."));
        Invoice detailed = invoiceRepository.findByIdWithDetails(invoiceId).orElse(locked);
        RefundEligibilityDto eligibility = evaluateRefundEligibilityInternal(detailed, false, LocalDateTime.now(), false);
        if (!eligibility.eligible()) {
            throw new BusinessRuleException("REFUND_NOT_ELIGIBLE", eligibility.fallbackMessage());
        }

        BigDecimal refundAmount = eligibility.refundableAmount();
        LocalDateTime now = LocalDateTime.now();

        // Đồng bộ bảng refund_requests để mọi giao dịch hoàn tiền đều có vết kiểm toán rõ ràng
        List<RefundRequest> pendingRequests = refundRequestRepository.findByInvoiceIdAndStatus(
                locked.getId(), RefundRequestStatus.PENDING);
        if (!pendingRequests.isEmpty()) {
            for (RefundRequest pending : pendingRequests) {
                pending.setStatus(RefundRequestStatus.APPROVED);
                pending.setRefundAmount(refundAmount);
                pending.setReviewedByUser(adminUser);
                pending.setReviewedAt(now);
                pending.setReviewNote(truncate(cleanReason, 500));
            }
            refundRequestRepository.saveAll(pendingRequests);
        } else {
            PaymentMethod method = resolveDefaultRefundMethod(locked.getId());
            RefundRequest auditRequest = new RefundRequest(
                    generateUniqueRefundCode(),
                    locked,
                    adminUser,
                    method,
                    truncate(cleanReason, 500),
                    refundAmount
            );
            auditRequest.setStatus(RefundRequestStatus.APPROVED);
            auditRequest.setReviewedByUser(adminUser);
            auditRequest.setReviewedAt(now);
            auditRequest.setReviewNote("Quản trị viên duyệt hoàn tiền trực tiếp");
            refundRequestRepository.save(auditRequest);
        }

        executeRefundOnLockedInvoice(locked, refundAmount, cleanReason);
    }

    @Override
    public RefundEligibilityDto evaluateRefundEligibility(Invoice invoice, boolean strictRequestRules) {
        return evaluateRefundEligibilityInternal(invoice, strictRequestRules, LocalDateTime.now(), true);
    }

    @Override
    public RefundEligibilityDto evaluateRefundEligibility(
            Invoice invoice,
            boolean strictRequestRules,
            boolean checkExistingOpenRequest
    ) {
        return evaluateRefundEligibilityInternal(
                invoice, strictRequestRules, LocalDateTime.now(), checkExistingOpenRequest);
    }

    @Override
    @Transactional
    public void executeRefundOnLockedInvoice(Invoice locked, BigDecimal refundAmount, String reason) {
        if (locked.getStatus() != InvoiceStatus.PAID) {
            throw new BusinessRuleException("INVOICE_NOT_PAID", "Chỉ được duyệt hoàn tiền cho hóa đơn đã thanh toán.");
        }
        String cleanReason = trimToNull(reason);
        BigDecimal effectiveRefund = refundAmount != null ? refundAmount : locked.getTotalAmount();
        String formattedRefund = formatMoney(effectiveRefund);

        locked.setStatus(InvoiceStatus.REFUNDED);
        locked.setNotes(truncate(
                cleanReason != null
                        ? "Hoàn tiền (" + formattedRefund + " đ): " + cleanReason
                        : "Hoàn tiền (" + formattedRefund + " đ)",
                500
        ));
        invoiceRepository.save(locked);

        List<Payment> payments = paymentRepository.findByInvoiceIdWithReceiver(locked.getId());
        for (Payment payment : payments) {
            if (payment.getStatus() == PaymentStatus.SUCCESS) {
                payment.setStatus(PaymentStatus.REFUNDED);
                payment.setNote(truncate(
                        cleanReason != null
                                ? "Đã hoàn " + formattedRefund + " đ: " + cleanReason
                                : "Đã hoàn " + formattedRefund + " đ",
                        300
                ));
                paymentRepository.save(payment);
            }
        }

        if (locked.getEnrollment() != null) {
            Enrollment enrollment = enrollmentRepository.findByIdForUpdate(locked.getEnrollment().getId())
                    .orElse(locked.getEnrollment());
            if (enrollment.getStatus() == EnrollmentStatus.ACTIVE || enrollment.getStatus() == EnrollmentStatus.PAUSED) {
                enrollment.setStatus(EnrollmentStatus.CANCELLED);
                enrollmentRepository.save(enrollment);
            }

            if (enrollment.getMartialClass() != null) {
                revertScheduledPromotionsForGroupEnrollment(
                        enrollment.getStudentProfile().getId(),
                        enrollment.getMartialClass().getId()
                );
            }

            // Hủy toàn bộ buổi kèm riêng 1-1 còn chờ duyệt/đã xác nhận gắn với gói 1-1 vừa hoàn tiền (BR-005, BR-007)
            List<PrivateSession> linkedSessions = privateSessionRepository.findByEnrollmentIdAndStatusIn(
                    enrollment.getId(),
                    EnumSet.of(PrivateSessionStatus.PENDING, PrivateSessionStatus.CONFIRMED)
            );
            for (PrivateSession ps : linkedSessions) {
                ps.setStatus(PrivateSessionStatus.CANCELLED_BY_STUDENT);
                ps.setCancelReason(truncate(
                        cleanReason != null ? "Hoàn tiền gói 1-1: " + cleanReason : "Đã hoàn tiền hóa đơn gói 1-1",
                        300
                ));
                privateSessionRepository.save(ps);
                revertScheduledPromotionsForPrivateSession(ps.getId());
            }
        }

        if (locked.getPrivateSession() != null) {
            PrivateSession ps = locked.getPrivateSession();
            if (ps.getStatus() == PrivateSessionStatus.CONFIRMED
                    || ps.getStatus() == PrivateSessionStatus.AWAITING_PAYMENT) {
                ps.setStatus(PrivateSessionStatus.CANCELLED_BY_STUDENT);
                ps.setCancelReason(truncate(
                        cleanReason != null ? "Hoàn tiền: " + cleanReason : "Đã hoàn tiền hóa đơn 1-1",
                        300
                ));
                privateSessionRepository.save(ps);
                revertScheduledPromotionsForPrivateSession(ps.getId());
            }
        }
    }

    private RefundEligibilityDto evaluateRefundEligibilityInternal(
            Invoice invoice,
            boolean strictRequestRules,
            LocalDateTime now,
            boolean checkExistingOpenRequest
    ) {
        if (invoice == null) {
            return RefundEligibilityDto.ineligible(
                    "error.REFUND_INVOICE_NOT_FOUND", null, "Không tìm thấy thông tin hóa đơn.");
        }
        if (invoice.getStatus() != InvoiceStatus.PAID) {
            return RefundEligibilityDto.ineligible(
                    "error.REFUND_INVOICE_NOT_PAID",
                    null,
                    "Chỉ áp dụng hoàn tiền cho hóa đơn đang ở trạng thái Đã thanh toán."
            );
        }
        if (checkExistingOpenRequest && refundRequestRepository.existsByInvoiceIdAndStatusIn(
                invoice.getId(), EnumSet.of(RefundRequestStatus.PENDING, RefundRequestStatus.APPROVED))) {
            return RefundEligibilityDto.ineligible(
                    "error.REFUND_ALREADY_OPEN",
                    null,
                    "Hóa đơn này đã có yêu cầu hoàn tiền đang chờ duyệt hoặc đã hoàn tất."
            );
        }

        if (invoice.getEnrollment() != null) {
            return evaluateEnrollmentRefund(invoice, invoice.getEnrollment(), strictRequestRules, now);
        }
        if (invoice.getPrivateSession() != null) {
            return evaluateStandalonePrivateRefund(invoice, invoice.getPrivateSession(), strictRequestRules, now);
        }
        return RefundEligibilityDto.ineligible(
                "error.REFUND_UNSUPPORTED_SOURCE",
                null,
                "Hóa đơn này không gắn gói học hoặc buổi tập hợp lệ để hoàn tiền."
        );
    }

    private RefundEligibilityDto evaluateEnrollmentRefund(
            Invoice invoice,
            Enrollment enrollment,
            boolean strictRequestRules,
            LocalDateTime now
    ) {
        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE && enrollment.getStatus() != EnrollmentStatus.PAUSED) {
            return RefundEligibilityDto.ineligible(
                    "error.REFUND_ENROLLMENT_INACTIVE",
                    null,
                    "Ghi danh không còn hiệu lực (đã hoàn thành, hết hạn hoặc đã hủy) nên không thể hoàn tiền."
            );
        }

        PackageType packageType = enrollment.getTuitionPackage().getPackageType();
        if (packageType == PackageType.PRIVATE_1ON1) {
            Integer totalSessions = enrollment.getTotalSessions();
            Integer remainingSessions = enrollment.getRemainingSessions();
            if (totalSessions == null || totalSessions <= 0 || remainingSessions == null || remainingSessions <= 0) {
                return RefundEligibilityDto.ineligible(
                        "error.REFUND_NO_REMAINING_SESSIONS",
                        null,
                        "Gói kèm riêng 1-1 đã sử dụng hết số buổi còn lại nên không thể hoàn tiền."
                );
            }
            BigDecimal refundAmount = calculatePrivatePackageRefundAmount(
                    invoice.getTotalAmount(), totalSessions, remainingSessions);
            BigDecimal retainedAmount = invoice.getTotalAmount().subtract(refundAmount);
            return new RefundEligibilityDto(
                    true,
                    "refund.eligible.privatePackage",
                    new Object[]{remainingSessions, totalSessions, REFUND_FEE_PERCENT},
                    "Đủ điều kiện hoàn tiền gói 1-1 theo số buổi còn lại ("
                            + remainingSessions + "/" + totalSessions + " buổi), khấu trừ 30% phí hoàn.",
                    refundAmount,
                    retainedAmount,
                    REFUND_FEE_PERCENT,
                    "refund.summary.privatePackage",
                    new Object[]{remainingSessions, totalSessions, formatMoney(refundAmount)},
                    "Còn " + remainingSessions + "/" + totalSessions + " buổi · Hoàn " + formatMoney(refundAmount) + " đ"
            );
        }

        // Gói tập nhóm: Học viên chỉ được gửi yêu cầu khi hóa đơn lập < 7 ngày VÀ chưa phát sinh điểm danh buổi nào
        if (strictRequestRules) {
            LocalDateTime createdAt = invoice.getCreatedAt();
            if (createdAt == null || !now.isBefore(createdAt.plusDays(AppConstants.REFUND_REQUEST_MAX_DAYS))) {
                return RefundEligibilityDto.ineligible(
                        "error.REFUND_EXPIRED_7_DAYS",
                        new Object[]{AppConstants.REFUND_REQUEST_MAX_DAYS},
                        "Hóa đơn đã quá thời hạn " + AppConstants.REFUND_REQUEST_MAX_DAYS
                                + " ngày kể từ ngày lập nên không đủ điều kiện yêu cầu hoàn tiền."
                );
            }

            long attendanceCount = countGroupEnrollmentAttendances(enrollment);
            if (attendanceCount > 0) {
                return RefundEligibilityDto.ineligible(
                        "error.REFUND_HAS_ATTENDANCE",
                        new Object[]{attendanceCount},
                        "Lớp nhóm đã phát sinh dữ liệu điểm danh của học viên (" + attendanceCount
                                + " buổi) nên không thể yêu cầu hoàn tiền."
                );
            }
        }

        BigDecimal refundAmount = calculateGroupRefundAmount(invoice.getTotalAmount());
        BigDecimal retainedFee = invoice.getTotalAmount().subtract(refundAmount);
        return new RefundEligibilityDto(
                true,
                "refund.eligible.groupPackage",
                new Object[]{AppConstants.REFUND_REQUEST_MAX_DAYS, REFUND_FEE_PERCENT},
                "Đủ điều kiện hoàn tiền gói lớp nhóm (lập dưới " + AppConstants.REFUND_REQUEST_MAX_DAYS
                        + " ngày, chưa phát sinh điểm danh), khấu trừ 30% phí hoàn.",
                refundAmount,
                retainedFee,
                REFUND_FEE_PERCENT,
                "refund.summary.groupPackage",
                new Object[]{formatMoney(refundAmount)},
                "Hoàn 70% giá trị hóa đơn (" + formatMoney(refundAmount) + " đ)"
        );
    }

    private RefundEligibilityDto evaluateStandalonePrivateRefund(
            Invoice invoice,
            PrivateSession ps,
            boolean strictRequestRules,
            LocalDateTime now
    ) {
        PrivateSessionStatus status = ps.getStatus();
        if (status == PrivateSessionStatus.COMPLETED || status == PrivateSessionStatus.NO_SHOW) {
            return RefundEligibilityDto.ineligible(
                    "error.REFUND_PRIVATE_COMPLETED_OR_NO_SHOW",
                    null,
                    "Buổi kèm riêng 1-1 đã hoàn thành hoặc học viên vắng mặt nên không được hoàn tiền."
            );
        }

        BigDecimal fullAmount = invoice.getTotalAmount().setScale(2, RoundingMode.HALF_UP);
        if (status == PrivateSessionStatus.CANCELLED_BY_INSTRUCTOR) {
            return new RefundEligibilityDto(
                    true,
                    "refund.eligible.privateInstructorCancelled",
                    null,
                    "HLV đã báo bận đột xuất — đủ điều kiện hoàn lại 100% học phí buổi lẻ 1-1.",
                    fullAmount,
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    0,
                    "refund.summary.privateFull",
                    new Object[]{formatMoney(fullAmount)},
                    "Hoàn 100% học phí (" + formatMoney(fullAmount) + " đ)"
            );
        }

        LocalDateTime sessionStart = LocalDateTime.of(ps.getSessionDate(), ps.getStartTime());
        if (status == PrivateSessionStatus.CANCELLED_BY_STUDENT) {
            if (strictRequestRules && isLateCancelledStandaloneSession(ps, sessionStart)) {
                return RefundEligibilityDto.ineligible(
                        "error.REFUND_PRIVATE_LATE_CANCELLED",
                        new Object[]{AppConstants.PRIVATE_CANCEL_FREE_HOURS},
                        "Buổi 1-1 đã bị hủy sát giờ dưới " + AppConstants.PRIVATE_CANCEL_FREE_HOURS
                                + " giờ nên không đủ điều kiện hoàn tiền."
                );
            }
            return new RefundEligibilityDto(
                    true,
                    "refund.eligible.privateSingle",
                    new Object[]{AppConstants.PRIVATE_CANCEL_FREE_HOURS},
                    "Buổi đặt lẻ 1-1 được hủy đúng quy định (trước ít nhất "
                            + AppConstants.PRIVATE_CANCEL_FREE_HOURS + " giờ) — hoàn 100% học phí.",
                    fullAmount,
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    0,
                    "refund.summary.privateFull",
                    new Object[]{formatMoney(fullAmount)},
                    "Hoàn 100% học phí (" + formatMoney(fullAmount) + " đ)"
            );
        }

        if (status == PrivateSessionStatus.CONFIRMED || status == PrivateSessionStatus.AWAITING_PAYMENT) {
            long minutesUntilStart = Duration.between(now, sessionStart).toMinutes();
            if (strictRequestRules && minutesUntilStart < AppConstants.PRIVATE_CANCEL_FREE_HOURS * 60L) {
                return RefundEligibilityDto.ineligible(
                        "error.REFUND_PRIVATE_LESS_THAN_12H",
                        new Object[]{AppConstants.PRIVATE_CANCEL_FREE_HOURS},
                        "Còn dưới " + AppConstants.PRIVATE_CANCEL_FREE_HOURS
                                + " giờ trước khi buổi học bắt đầu nên không đủ điều kiện hoàn tiền."
                );
            }
            return new RefundEligibilityDto(
                    true,
                    "refund.eligible.privateSingle",
                    new Object[]{AppConstants.PRIVATE_CANCEL_FREE_HOURS},
                    "Buổi đặt lẻ 1-1 đủ điều kiện hoàn 100% học phí và tự động hủy lịch tập.",
                    fullAmount,
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP),
                    0,
                    "refund.summary.privateFull",
                    new Object[]{formatMoney(fullAmount)},
                    "Hoàn 100% học phí (" + formatMoney(fullAmount) + " đ)"
            );
        }

        return RefundEligibilityDto.ineligible(
                "error.REFUND_PRIVATE_INVALID_STATUS",
                null,
                "Trạng thái buổi kèm riêng 1-1 hiện tại không hỗ trợ hoàn tiền."
        );
    }

    @Override
    public long countGroupEnrollmentAttendances(Enrollment enrollment) {
        Set<Long> classIds = new LinkedHashSet<>();
        if (enrollment.getMartialClass() != null) {
            classIds.add(enrollment.getMartialClass().getId());
        }
        List<ClassTransfer> transfers = classTransferRepository.findByEnrollmentIdWithDetails(enrollment.getId());
        for (ClassTransfer ct : transfers) {
            if (ct.getFromClass() != null) {
                classIds.add(ct.getFromClass().getId());
            }
            if (ct.getToClass() != null) {
                classIds.add(ct.getToClass().getId());
            }
        }
        if (classIds.isEmpty()) {
            return 0L;
        }
        return attendanceRepository.countAnyAttendanceForClassesSince(
                enrollment.getStudentProfile().getId(),
                classIds,
                enrollment.getStartDate()
        );
    }

    private boolean isLateCancelledStandaloneSession(PrivateSession ps, LocalDateTime sessionStart) {
        if (ps.getCancelReason() != null && ps.getCancelReason().contains(LATE_CANCEL_MARKER)) {
            return true;
        }
        return ps.getUpdatedAt() != null
                && Duration.between(ps.getUpdatedAt(), sessionStart).toMinutes()
                < AppConstants.PRIVATE_CANCEL_FREE_HOURS * 60L;
    }

    private BigDecimal calculateGroupRefundAmount(BigDecimal invoiceTotalAmount) {
        return invoiceTotalAmount
                .multiply(AppConstants.REFUND_PACKAGE_RATE)
                .setScale(0, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculatePrivatePackageRefundAmount(
            BigDecimal invoiceTotalAmount,
            int totalSessions,
            int remainingSessions
    ) {
        return invoiceTotalAmount
                .multiply(BigDecimal.valueOf(remainingSessions))
                .multiply(AppConstants.REFUND_PACKAGE_RATE)
                .divide(BigDecimal.valueOf(totalSessions), 0, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void revertScheduledPromotionsForGroupEnrollment(Long studentProfileId, Long martialClassId) {
        if (enrollmentRepository.existsByStudentProfileIdAndMartialClassIdAndStatusIn(
                studentProfileId, martialClassId, EnumSet.of(EnrollmentStatus.ACTIVE))) {
            return;
        }
        List<BeltPromotion> scheduledPromotions = beltPromotionRepository.findScheduledOnClassFromDate(
                studentProfileId,
                martialClassId,
                BeltPromotionStatus.SCHEDULED,
                LocalDate.now()
        );
        for (BeltPromotion promotion : scheduledPromotions) {
            promotion.setClassSession(null);
            promotion.setStatus(BeltPromotionStatus.NOMINATED);
        }
        if (!scheduledPromotions.isEmpty()) {
            beltPromotionRepository.saveAll(scheduledPromotions);
        }
    }

    private void revertScheduledPromotionsForPrivateSession(Long privateSessionId) {
        List<BeltPromotion> scheduledPromotions = beltPromotionRepository
                .findByPrivateSessionIdAndStatus(privateSessionId, BeltPromotionStatus.SCHEDULED);
        for (BeltPromotion promotion : scheduledPromotions) {
            promotion.setPrivateSession(null);
            promotion.setStatus(BeltPromotionStatus.NOMINATED);
        }
        if (!scheduledPromotions.isEmpty()) {
            beltPromotionRepository.saveAll(scheduledPromotions);
        }
    }

    private PaymentMethod resolveDefaultRefundMethod(Long invoiceId) {
        return paymentRepository.findByInvoiceIdWithReceiver(invoiceId).stream()
                .filter(p -> p.getStatus() == PaymentStatus.SUCCESS)
                .findFirst()
                .map(Payment::getPaymentMethod)
                .orElse(PaymentMethod.CASH);
    }

    private String generateUniqueInvoiceCode() {
        long seq = invoiceRepository.count() + 1;
        String code = CodeGeneratorUtil.generateInvoiceCode(seq);
        while (invoiceRepository.existsByInvoiceCode(code)) {
            seq++;
            code = CodeGeneratorUtil.generateInvoiceCode(seq);
        }
        return code;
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

    private InvoiceSummaryDto toSummaryDto(Invoice inv) {
        String targetDesc = buildTargetDescription(inv);
        return new InvoiceSummaryDto(
                inv.getId(),
                inv.getInvoiceCode(),
                inv.getStudentProfile().getId(),
                inv.getStudentProfile().getStudentCode(),
                inv.getStudentProfile().getUser().getFullName(),
                inv.getEnrollment() != null ? inv.getEnrollment().getId() : null,
                targetDesc,
                inv.getSubtotalAmount(),
                inv.getDiscountAmount(),
                inv.getTotalAmount(),
                inv.getStatus(),
                inv.getDueDate(),
                inv.getCreatedAt()
        );
    }

    private InvoiceDetailDto toDetailDto(Invoice inv) {
        List<PaymentRecordDto> payments = paymentRepository.findByInvoiceIdWithReceiver(inv.getId()).stream()
                .map(p -> new PaymentRecordDto(
                        p.getId(),
                        p.getAmount(),
                        p.getPaymentMethod(),
                        p.getTransactionRef(),
                        p.getPaidAt(),
                        p.getReceivedByUser() != null ? p.getReceivedByUser().getFullName() : "Cổng thanh toán",
                        p.getStatus(),
                        p.getNote(),
                        p.getProofImageUrl(),
                        p.getCreatedAt()
                ))
                .toList();

        List<RefundRequestDto> refundRequests = refundRequestRepository.findByInvoiceIdWithDetails(inv.getId()).stream()
                .map(rr -> toRefundRequestDto(rr, inv))
                .toList();
        RefundEligibilityDto eligibility = evaluateRefundEligibilityInternal(inv, true, LocalDateTime.now(), true);

        Enrollment enrollment = inv.getEnrollment();
        PrivateSession privateSession = inv.getPrivateSession();
        return new InvoiceDetailDto(
                inv.getId(),
                inv.getInvoiceCode(),
                inv.getStudentProfile().getId(),
                inv.getStudentProfile().getStudentCode(),
                inv.getStudentProfile().getUser().getFullName(),
                inv.getStudentProfile().getUser().getEmail(),
                enrollment != null ? enrollment.getId() : null,
                privateSession != null ? privateSession.getId() : null,
                buildTargetDescription(inv),
                enrollment != null ? enrollment.getTuitionPackage().getName() : null,
                enrollment != null && enrollment.getMartialClass() != null
                        ? enrollment.getMartialClass().getName() : null,
                inv.getSubtotalAmount(),
                inv.getDiscountAmount(),
                inv.getTotalAmount(),
                inv.getStatus(),
                inv.getDueDate(),
                inv.getIssuedByUser() != null ? inv.getIssuedByUser().getFullName() : "Hệ thống",
                inv.getNotes(),
                inv.getCreatedAt(),
                payments,
                eligibility,
                refundRequests
        );
    }

    private RefundRequestDto toRefundRequestDto(RefundRequest rr, Invoice inv) {
        BigDecimal retainedFee = inv.getTotalAmount().subtract(rr.getRefundAmount());
        return new RefundRequestDto(
                rr.getId(),
                rr.getRequestCode(),
                inv.getId(),
                inv.getInvoiceCode(),
                inv.getStudentProfile().getStudentCode(),
                inv.getStudentProfile().getUser().getFullName(),
                inv.getStudentProfile().getUser().getEmail(),
                buildTargetDescription(inv),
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
                null
        );
    }

    @Override
    public String buildTargetDescription(Invoice inv) {
        if (inv.getEnrollment() != null) {
            Enrollment e = inv.getEnrollment();
            String pkgName = e.getTuitionPackage().getName();
            if (e.getMartialClass() != null) {
                return pkgName + " — Lớp " + e.getMartialClass().getName();
            }
            return pkgName + " (Gói kèm riêng 1-1)";
        }
        if (inv.getPrivateSession() != null) {
            PrivateSession ps = inv.getPrivateSession();
            return "Kèm riêng 1-1 " + ps.getMartialArt().getName()
                    + " — HLV " + ps.getInstructorProfile().getUser().getFullName()
                    + " (" + DateTimeUtil.formatDate(ps.getSessionDate())
                    + " " + DateTimeUtil.formatTimeRange(ps.getStartTime(), ps.getEndTime()) + ")";
        }
        return "Hóa đơn dịch vụ võ đường";
    }

    private String formatMoney(BigDecimal amount) {
        if (amount == null) {
            return "0";
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return df.format(amount);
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
