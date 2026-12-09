package com.martialartssystem.controller.api;

import com.martialartssystem.dto.booking.AvailableTimeSlotDto;
import com.martialartssystem.service.booking.PrivateSessionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * REST endpoint phục vụ AJAX lấy khung giờ rảnh thực tế của HLV theo ngày (đã trừ lịch lớp nhóm & lịch 1-1).
 */
@RestController
@RequestMapping("/api/v1/instructors")
public class InstructorSlotApiController {

    private final PrivateSessionService privateSessionService;

    public InstructorSlotApiController(PrivateSessionService privateSessionService) {
        this.privateSessionService = privateSessionService;
    }

    @GetMapping("/{id}/available-slots")
    public List<AvailableTimeSlotDto> getAvailableSlots(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return privateSessionService.getAvailableSlots(id, date);
    }
}
