package com.martialartssystem.service.dashboard;

import com.martialartssystem.dto.dashboard.AdminDashboardDto;
import com.martialartssystem.dto.dashboard.InstructorDashboardDto;
import com.martialartssystem.dto.dashboard.RevenueReportDto;
import com.martialartssystem.dto.dashboard.StaffDashboardDto;
import com.martialartssystem.dto.dashboard.StudentDashboardDto;

public interface DashboardService {

    RevenueReportDto getRevenueReport();

    AdminDashboardDto getAdminDashboard();

    StaffDashboardDto getStaffDashboard();

    InstructorDashboardDto getInstructorDashboard(Long instructorUserId);

    StudentDashboardDto getStudentDashboard(Long studentUserId);
}
