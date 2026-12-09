package com.martialartssystem.service.finance.impl;

import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.PaymentMethod;
import com.martialartssystem.enums.PaymentStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.catalog.BeltRank;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.finance.Invoice;
import com.martialartssystem.model.finance.Payment;
import com.martialartssystem.model.iam.User;
import com.martialartssystem.model.progression.UserBelt;
import com.martialartssystem.model.training.MartialClass;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.finance.InvoiceRepository;
import com.martialartssystem.repository.finance.PaymentRepository;
import com.martialartssystem.repository.iam.UserRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.service.common.ImageStorageService;
import com.martialartssystem.service.finance.PaymentService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Set<PaymentMethod> SUPPORTED_METHODS =
            EnumSet.of(PaymentMethod.CASH, PaymentMethod.BANK_TRANSFER);
    private static final String PAYMENT_PROOF_FOLDER = "payment-proofs";

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PrivateSessionRepository privateSessionRepository;
    private final MartialClassRepository martialClassRepository;
    private final BeltRankRepository beltRankRepository;
    private final UserBeltRepository userBeltRepository;
    private final UserRepository userRepository;
    private final ImageStorageService imageStorageService;

    public PaymentServiceImpl(
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            EnrollmentRepository enrollmentRepository,
            PrivateSessionRepository privateSessionRepository,
            MartialClassRepository martialClassRepository,
            BeltRankRepository beltRankRepository,
            UserBeltRepository userBeltRepository,
            UserRepository userRepository,
            ImageStorageService imageStorageService
    ) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.privateSessionRepository = privateSessionRepository;
        this.martialClassRepository = martialClassRepository;
        this.beltRankRepository = beltRankRepository;
        this.userBeltRepository = userBeltRepository;
        this.userRepository = userRepository;
        this.imageStorageService = imageStorageService;
    }

    @Override
    @Transactional
    public void confirmOfflinePaymentByStaff(
            Long invoiceId,
            PaymentMethod method,
            String transactionRef,
            String note,
            Long staffUserId
    ) {
        if (method == null || !SUPPORTED_METHODS.contains(method)) {
            throw new BusinessRuleException(
                    "INVALID_PAYMENT_METHOD",
                    "Hệ thống chỉ hỗ trợ xác nhận Tiền mặt tại quầy hoặc Chuyển khoản ngân hàng."
            );
        }

        User staffUser = userRepository.findById(staffUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên thu ngân."));

        // Khóa bi quan hóa đơn chống thu trùng 2 lần (BR-005)
        Invoice lockedInvoice = invoiceRepository.findByIdForUpdate(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn mã #" + invoiceId + "."));

        assertInvoicePayable(lockedInvoice);

        String customRef = trimToNull(transactionRef);
        String staffNote = trimToNull(note);
        List<Payment> pendingPayments = paymentRepository
                .findByInvoiceIdAndStatusOrderByCreatedAtDescIdDesc(lockedInvoice.getId(), PaymentStatus.PENDING);

        Payment reusablePending = null;
        if (method == PaymentMethod.BANK_TRANSFER) {
            reusablePending = pendingPayments.stream()
                    .filter(p -> p.getPaymentMethod() == PaymentMethod.BANK_TRANSFER)
                    .findFirst()
                    .orElse(null);
        }

        if (reusablePending != null) {
            reusablePending.setPaymentMethod(PaymentMethod.BANK_TRANSFER);
            reusablePending.setStatus(PaymentStatus.SUCCESS);
            reusablePending.setPaidAt(LocalDateTime.now());
            reusablePending.setReceivedByUser(staffUser);
            if (customRef != null) {
                reusablePending.setTransactionRef(customRef);
            } else if (trimToNull(reusablePending.getTransactionRef()) == null) {
                reusablePending.setTransactionRef(generateTransactionRef(lockedInvoice.getInvoiceCode()));
            }
            reusablePending.setNote(truncate(
                    staffNote != null ? staffNote : "Đã đối soát ảnh chuyển khoản thành công",
                    300
            ));
            paymentRepository.save(reusablePending);
            closeOtherPendingPayments(
                    pendingPayments,
                    reusablePending.getId(),
                    "Đã tất toán bằng giao dịch chuyển khoản được xác nhận"
            );
        } else {
            closeOtherPendingPayments(
                    pendingPayments,
                    null,
                    "Học viên đã thanh toán bằng " + method.getDisplayName() + " tại quầy"
            );
            String resolvedRef = customRef != null
                    ? customRef
                    : generateTransactionRef(lockedInvoice.getInvoiceCode());

            Payment payment = new Payment(lockedInvoice, lockedInvoice.getTotalAmount(), method, PaymentStatus.SUCCESS);
            payment.setTransactionRef(resolvedRef);
            payment.setPaidAt(LocalDateTime.now());
            payment.setReceivedByUser(staffUser);
            payment.setNote(truncate(
                    staffNote != null ? staffNote : "Xác nhận thanh toán đủ 1 lần tại quầy",
                    300
            ));
            paymentRepository.save(payment);
        }

        markInvoicePaidAndActivateTarget(lockedInvoice);
    }

    @Override
    @Transactional
    public void submitStudentBankTransferProof(
            Long invoiceId,
            Long studentUserId,
            MultipartFile proofImage
    ) {
        Invoice lockedInvoice = invoiceRepository.findByIdForUpdate(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn mã #" + invoiceId + "."));
        Invoice invoice = invoiceRepository.findByIdWithDetails(lockedInvoice.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hóa đơn mã #" + invoiceId + "."));

        if (!invoice.getStudentProfile().getUser().getId().equals(studentUserId)) {
            throw new AccessDeniedException("Bạn không có quyền gửi minh chứng cho hóa đơn của học viên khác.");
        }

        assertInvoicePayable(invoice);

        List<Payment> pendingPayments = paymentRepository
                .findByInvoiceIdAndStatusOrderByCreatedAtDescIdDesc(invoice.getId(), PaymentStatus.PENDING);

        Payment existingPendingTransfer = pendingPayments.stream()
                .filter(p -> p.getPaymentMethod() == PaymentMethod.BANK_TRANSFER)
                .findFirst()
                .orElse(null);

        if (existingPendingTransfer != null && trimToNull(existingPendingTransfer.getProofImageUrl()) != null) {
            throw new BusinessRuleException(
                    "PROOF_ALREADY_SUBMITTED",
                    "Bạn đã gửi hình ảnh minh chứng chuyển khoản cho hóa đơn này và đang chờ Lễ tân xác nhận."
            );
        }

        if (proofImage == null || proofImage.isEmpty()) {
            throw new BusinessRuleException(
                    "PROOF_IMAGE_REQUIRED",
                    "Vui lòng tải lên hình ảnh chụp màn hình chuyển khoản thành công."
            );
        }

        String storedImageUrl = imageStorageService.storeImage(
                proofImage,
                PAYMENT_PROOF_FOLDER,
                "inv-" + invoice.getId()
        );
        deleteNewFileOnRollback(storedImageUrl);

        if (existingPendingTransfer != null) {
            existingPendingTransfer.setProofImageUrl(storedImageUrl);
            existingPendingTransfer.setNote("Đã gửi ảnh minh chứng chuyển khoản — chờ Lễ tân xác nhận");
            paymentRepository.save(existingPendingTransfer);
            closeOtherPendingPayments(
                    pendingPayments,
                    existingPendingTransfer.getId(),
                    "Đã thay thế bởi yêu cầu chuyển khoản mới"
            );
        } else {
            closeOtherPendingPayments(
                    pendingPayments,
                    null,
                    "Đã thay thế bởi yêu cầu chuyển khoản mới"
            );
            Payment pendingTransfer = new Payment(
                    invoice,
                    invoice.getTotalAmount(),
                    PaymentMethod.BANK_TRANSFER,
                    PaymentStatus.PENDING
            );
            pendingTransfer.setTransactionRef(generateTransactionRef(invoice.getInvoiceCode()));
            pendingTransfer.setProofImageUrl(storedImageUrl);
            pendingTransfer.setNote("Đã gửi ảnh minh chứng chuyển khoản — chờ Lễ tân xác nhận");
            paymentRepository.save(pendingTransfer);
        }
    }

    private void assertInvoicePayable(Invoice invoice) {
        if (invoice.getStatus() != InvoiceStatus.UNPAID) {
            throw new BusinessRuleException(
                    "INVOICE_NOT_UNPAID",
                    "Hóa đơn " + invoice.getInvoiceCode() + " hiện ở trạng thái '"
                            + invoice.getStatus().getDisplayName() + "', không thể thanh toán."
            );
        }
        if (paymentRepository.existsByInvoiceIdAndStatus(invoice.getId(), PaymentStatus.SUCCESS)) {
            throw new BusinessRuleException(
                    "INVOICE_ALREADY_PAID",
                    "Hóa đơn " + invoice.getInvoiceCode() + " đã có giao dịch thanh toán thành công."
            );
        }
        if (invoice.getPrivateSession() != null) {
            LocalDateTime now = LocalDateTime.now();
            if (invoice.getDueDate() != null && invoice.getDueDate().isBefore(now)) {
                throw new BusinessRuleException(
                        "PRIVATE_INVOICE_EXPIRED",
                        "Hóa đơn đặt lẻ 1-1 " + invoice.getInvoiceCode()
                                + " đã quá hạn thanh toán nên không thể xác nhận."
                );
            }
            PrivateSession ps = privateSessionRepository
                    .findByIdWithDetails(invoice.getPrivateSession().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi kèm riêng 1-1 liên kết hóa đơn."));
            if (ps.getStatus() != PrivateSessionStatus.AWAITING_PAYMENT) {
                throw new BusinessRuleException(
                        "PRIVATE_SESSION_NOT_AWAITING_PAYMENT",
                        "Buổi kèm riêng 1-1 hiện ở trạng thái '" + ps.getStatus().getDisplayName()
                                + "', không thể thanh toán."
                );
            }
            LocalDateTime sessionStart = LocalDateTime.of(ps.getSessionDate(), ps.getStartTime());
            if (!sessionStart.isAfter(now)) {
                throw new BusinessRuleException(
                        "PRIVATE_SESSION_ALREADY_STARTED",
                        "Buổi kèm riêng 1-1 đã qua giờ bắt đầu nên không thể thanh toán xác nhận."
                );
            }
        }
    }

    private void markInvoicePaidAndActivateTarget(Invoice lockedInvoice) {
        lockedInvoice.setStatus(InvoiceStatus.PAID);
        invoiceRepository.save(lockedInvoice);

        if (lockedInvoice.getEnrollment() != null) {
            Enrollment enrollment = enrollmentRepository.findByIdWithDetails(lockedInvoice.getEnrollment().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ghi danh liên kết hóa đơn."));

            if (enrollment.getStatus() == EnrollmentStatus.PENDING_PAYMENT) {
                if (enrollment.getMartialClass() != null) {
                    // BR-013: Kiểm tra lại sĩ số dưới Pessimistic Lock khi kích hoạt ACTIVE
                    MartialClass lockedClass = martialClassRepository
                            .findByIdForUpdate(enrollment.getMartialClass().getId())
                            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học."));
                    if (lockedClass.getStatus() != MartialClassStatus.OPEN
                            && lockedClass.getStatus() != MartialClassStatus.IN_PROGRESS) {
                        throw new BusinessRuleException(
                                "CLASS_NOT_OPEN",
                                "Lớp " + lockedClass.getName() + " hiện không còn mở hoạt động ("
                                        + lockedClass.getStatus().getDisplayName() + "), không thể kích hoạt ghi danh."
                        );
                    }
                    long activeCount = enrollmentRepository.countByMartialClassIdAndStatus(
                            lockedClass.getId(), EnrollmentStatus.ACTIVE);
                    if (activeCount >= lockedClass.getMaxStudents()) {
                        throw new BusinessRuleException(
                                "CLASS_FULL_ON_ACTIVATION",
                                "Lớp " + lockedClass.getName() + " vừa hết chỗ trống trước khi hóa đơn được thanh toán."
                        );
                    }
                }

                enrollment.setStatus(EnrollmentStatus.ACTIVE);
                enrollmentRepository.save(enrollment);

                initializeEntryBeltIfApplicable(enrollment);
            }
        }
        if (lockedInvoice.getPrivateSession() != null) {
            PrivateSession privateSession = privateSessionRepository
                    .findByIdWithDetails(lockedInvoice.getPrivateSession().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi kèm riêng 1-1 liên kết hóa đơn."));

            if (privateSession.getStatus() == PrivateSessionStatus.AWAITING_PAYMENT) {
                privateSession.setStatus(PrivateSessionStatus.CONFIRMED);
                privateSessionRepository.save(privateSession);
            } else if (privateSession.getStatus() != PrivateSessionStatus.CONFIRMED) {
                throw new BusinessRuleException(
                        "PRIVATE_SESSION_NOT_AWAITING_PAYMENT",
                        "Buổi kèm riêng 1-1 hiện ở trạng thái '" + privateSession.getStatus().getDisplayName()
                                + "', không thể kích hoạt xác nhận."
                );
            }
        }
    }

    private void initializeEntryBeltIfApplicable(Enrollment enrollment) {
        MartialArt martialArt = enrollment.getMartialClass() != null
                ? enrollment.getMartialClass().getMartialArt()
                : enrollment.getTuitionPackage().getMartialArt();

        // Edge Case #5 & ADR-010: Tuyệt đối không tạo đai cho môn has_belt_system = false (Boxing, MMA, Sanda...)
        if (martialArt == null || !martialArt.isHasBeltSystem()) {
            return;
        }

        User studentUser = enrollment.getStudentProfile().getUser();
        userRepository.findByIdForUpdate(studentUser.getId());
        boolean alreadyHasBelt = userBeltRepository
                .findCurrentByUserIdAndMartialArtId(studentUser.getId(), martialArt.getId())
                .isPresent();
        if (alreadyHasBelt) {
            return;
        }

        List<BeltRank> ranks = beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(martialArt.getId());
        if (ranks.isEmpty()) {
            return;
        }

        BeltRank entryBelt = ranks.get(0);
        UserBelt userBelt = new UserBelt(studentUser, entryBelt, LocalDate.now(), true);
        userBelt.setNotes("Khởi tạo cấp đai nhập môn tự động khi kích hoạt khóa học.");
        userBeltRepository.save(userBelt);
    }

    private void closeOtherPendingPayments(List<Payment> pendingPayments, Long keepPaymentId, String reason) {
        List<Payment> toClose = new ArrayList<>();
        for (Payment pending : pendingPayments) {
            if (keepPaymentId != null && keepPaymentId.equals(pending.getId())) {
                continue;
            }
            pending.setStatus(PaymentStatus.FAILED);
            pending.setNote(truncate(reason, 300));
            toClose.add(pending);
        }
        if (!toClose.isEmpty()) {
            paymentRepository.saveAll(toClose);
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }

    private String generateTransactionRef(String invoiceCode) {
        String shortUuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "TXN-" + invoiceCode + "-" + shortUuid;
    }

    private void deleteNewFileOnRollback(String storedImageUrl) {
        if (storedImageUrl != null && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) {
                        imageStorageService.deleteManagedImage(storedImageUrl);
                    }
                }
            });
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
