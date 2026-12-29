package com.mits.student_placment.controller;

import com.mits.student_placment.dto.ApplicationStatusRequest;
import com.mits.student_placment.service.PlacementApplicationService;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
public class PlacementApplicationController {

    private final PlacementApplicationService applicationService;

    public PlacementApplicationController(
            PlacementApplicationService applicationService) {

        this.applicationService = applicationService;
    }

    // Student: Apply for a drive
    @PostMapping("/apply/{driveId}")
    public Object applyForDrive(
            @PathVariable Long driveId,
            HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        if (studentId == null) {
            throw new RuntimeException("Please login first");
        }

        return applicationService.applyForDrive(studentId, driveId);
    }

    // Student: View my applications
    @GetMapping("/my")
    public Object getMyApplications(HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        if (studentId == null) {
            throw new RuntimeException("Please login first");
        }

        return applicationService.getMyApplications(studentId);
    }

    // Admin: View all applications
    @GetMapping
    public Object getAllApplications() {

        return applicationService.getAllApplications();
    }

    // Admin: Update application status
    @PutMapping("/{applicationId}/status")
    public Object updateStatus(
            @PathVariable Long applicationId,
            @RequestBody ApplicationStatusRequest request) {

        return applicationService.updateStatus(
                applicationId, request.getStatus());
    }
}