package com.mits.student_placment.controller;

import com.mits.student_placment.dto.AdminLoginRequest;
import com.mits.student_placment.service.AdminService;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Temporary development endpoint.
    // Remove or restrict after creating your first admin.
    @PostMapping("/setup")
    public Object createAdmin(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password) {

        return adminService.createAdmin(name, email, password);
    }

    @PostMapping("/login")
    public Object login(
            @RequestBody AdminLoginRequest request,
            HttpSession session) {

        var admin = adminService.login(request);

        session.setAttribute("adminId", admin.getId());

        return admin;
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {

        session.removeAttribute("adminId");

        return "Admin logged out successfully";
    }
}