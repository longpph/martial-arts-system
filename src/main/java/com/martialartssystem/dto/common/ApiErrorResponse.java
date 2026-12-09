package com.martialartssystem.dto.common;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;

import com.martialartssystem.constant.AppConstants;

public record ApiErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String error,
        String code,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
    public static ApiErrorResponse of(
            int status,
            String error,
            String code,
            String message,
            String path,
            Map<String, String> fieldErrors
    ) {
        return new ApiErrorResponse(
                OffsetDateTime.now(ZoneId.of(AppConstants.TIMEZONE_ID)),
                status,
                error,
                code,
                message,
                path,
                fieldErrors == null ? Map.of() : fieldErrors
        );
    }
}
