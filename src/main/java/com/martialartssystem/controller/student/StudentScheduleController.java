package com.martialartssystem.controller.student;

import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.training.AttendanceService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/student/schedule")
public class StudentScheduleController {

    private final AttendanceService attendanceService;

    public StudentScheduleController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public String mySchedule(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("scheduleView", attendanceService.getStudentScheduleAndAttendance(principal.getId()));
        return "student/schedule";
    }
}
