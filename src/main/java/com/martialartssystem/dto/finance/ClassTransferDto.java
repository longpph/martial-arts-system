package com.martialartssystem.dto.finance;

import java.time.LocalDateTime;

public record ClassTransferDto(
        Long id,
        Long enrollmentId,
        String fromClassCode,
        String fromClassName,
        String toClassCode,
        String toClassName,
        String reason,
        String transferredByName,
        LocalDateTime transferredAt
) {
}
