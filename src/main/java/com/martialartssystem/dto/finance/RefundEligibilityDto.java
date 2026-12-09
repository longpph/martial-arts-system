package com.martialartssystem.dto.finance;

import java.math.BigDecimal;

public record RefundEligibilityDto(
        boolean eligible,
        String messageKey,
        Object[] messageArgs,
        String fallbackMessage,
        BigDecimal refundableAmount,
        BigDecimal retainedFeeAmount,
        int feePercent,
        String summaryKey,
        Object[] summaryArgs,
        String fallbackSummary
) {
    public static RefundEligibilityDto ineligible(
            String messageKey,
            Object[] messageArgs,
            String fallbackMessage
    ) {
        return new RefundEligibilityDto(
                false,
                messageKey,
                messageArgs,
                fallbackMessage,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                0,
                null,
                null,
                null
        );
    }
}
