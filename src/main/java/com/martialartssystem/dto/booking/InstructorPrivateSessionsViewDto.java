package com.martialartssystem.dto.booking;

import java.math.BigDecimal;
import java.util.List;

public record InstructorPrivateSessionsViewDto(
        boolean acceptingPrivate,
        BigDecimal privateHourlyRate,
        List<PrivateRoomOptionDto> activeRooms,
        List<PrivateSessionDto> sessions
) {
}
