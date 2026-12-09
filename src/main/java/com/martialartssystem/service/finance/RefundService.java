package com.martialartssystem.service.finance;

import com.martialartssystem.dto.finance.RefundRequestDto;
import com.martialartssystem.dto.finance.RefundRequestForm;
import com.martialartssystem.enums.RefundRequestStatus;

import java.util.List;

public interface RefundService {

    Long createRefundRequest(Long invoiceId, RefundRequestForm form, Long actorUserId, boolean staffOperation);

    void cancelRefundRequest(Long refundRequestId, Long studentUserId);

    void approveRefundRequest(Long refundRequestId, Long adminUserId, String reviewNote);

    void rejectRefundRequest(Long refundRequestId, Long adminUserId, String reviewNote);

    List<RefundRequestDto> findAllForAdmin(RefundRequestStatus status);
}
