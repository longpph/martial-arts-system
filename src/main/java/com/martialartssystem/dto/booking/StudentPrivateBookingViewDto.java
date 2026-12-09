package com.martialartssystem.dto.booking;

import java.util.List;

public record StudentPrivateBookingViewDto(
        List<PrivateInstructorOptionDto> instructors,
        List<PrivatePackageOptionDto> activePrivatePackages,
        List<PrivateSessionDto> sessions
) {
}
