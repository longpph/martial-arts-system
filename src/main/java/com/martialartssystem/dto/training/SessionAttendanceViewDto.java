package com.martialartssystem.dto.training;

import java.util.List;

public record SessionAttendanceViewDto(
        ClassSessionDto session,
        boolean editable,
        String editWindowMessage,
        List<AttendanceRowDto> rows
) {
}
