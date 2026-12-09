package com.martialartssystem.service.finance;

import com.martialartssystem.enums.PaymentMethod;
import org.springframework.web.multipart.MultipartFile;

public interface PaymentService {

    void confirmOfflinePaymentByStaff(
            Long invoiceId,
            PaymentMethod method,
            String transactionRef,
            String note,
            Long staffUserId
    );

    void submitStudentBankTransferProof(
            Long invoiceId,
            Long studentUserId,
            MultipartFile proofImage
    );
}
