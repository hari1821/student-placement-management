package com.mits.student_placment.controller;

import com.mits.student_placment.dto.AdminLoginRequest;
import com.mits.student_placment.service.AdminService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // TEMPORARY ADMIN SETUP
    // Restrict or remove after creating your first admin.
    @PostMapping("/setup")
    public Object createAdmin(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password) {

        return adminService.createAdmin(name, email, password);
    }

    // ADMIN LOGIN
    @PostMapping("/login")
    public Object login(
            @Valid @RequestBody AdminLoginRequest request,
            HttpServletRequest httpRequest) {

        var admin = adminService.login(request);

        if (admin == null) {
            throw new RuntimeException("Invalid admin email or password");
        }

        // Invalidate the previous session, if one exists.
        HttpSession oldSession = httpRequest.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        // Create a fresh session for the admin.
        HttpSession newSession = httpRequest.getSession(true);

        newSession.setAttribute("adminId", admin.getId());

        return admin;
    }

    // ADMIN LOGOUT
    @PostMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "Admin logged out successfully";
    }
}