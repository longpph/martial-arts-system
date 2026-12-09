package com.martialartssystem.controller.instructor;

import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.dashboard.DashboardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/instructor/dashboard")
public class InstructorDashboardController {

    private final DashboardService dashboardService;

    public InstructorDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String dashboard(
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        model.addAttribute("dashboard", dashboardService.getInstructorDashboard(principal.getId()));
        return "instructor/dashboard";
    }
}
