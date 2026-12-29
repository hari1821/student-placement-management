package com.mits.student_placment.controller;

import com.mits.student_placment.service.AdminDashboardService;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    public AdminDashboardController(
            AdminDashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public Object getDashboardStats(HttpSession session) {

        Long adminId = (Long) session.getAttribute("adminId");

        if (adminId == null) {
            throw new RuntimeException("Admin login required");
        }

        return dashboardService.getDashboardStats();
    }
}