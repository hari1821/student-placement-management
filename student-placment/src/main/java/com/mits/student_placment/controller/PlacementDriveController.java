package com.mits.student_placment.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.mits.student_placment.dto.PlacementDriveRequest;
import com.mits.student_placment.dto.PlacementDriveResponse;
import com.mits.student_placment.dto.EligibilityResponse;
import com.mits.student_placment.service.PlacementDriveService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/drives")
public class PlacementDriveController {

    private final PlacementDriveService driveService;

    public PlacementDriveController(PlacementDriveService driveService) {
        this.driveService = driveService;
    }

    // ADD DRIVE
    @PostMapping
    public PlacementDriveResponse addDrive(
            @Valid @RequestBody PlacementDriveRequest request) {

        return driveService.addDrive(request);
    }

    // GET ALL DRIVES
    @GetMapping
    public List<PlacementDriveResponse> getAllDrives() {
        return driveService.getAllDrives();
    }

    // GET DRIVE BY ID
    @GetMapping("/{id}")
    public PlacementDriveResponse getDriveById(
            @PathVariable Long id) {

        return driveService.getDriveById(id);
    }

    // UPDATE DRIVE
    @PutMapping("/{id}")
    public PlacementDriveResponse updateDrive(
            @PathVariable Long id,
            @Valid @RequestBody PlacementDriveRequest request) {

        return driveService.updateDrive(id, request);
    }

    // DELETE DRIVE
    @DeleteMapping("/{id}")
    public String deleteDrive(@PathVariable Long id) {

        driveService.deleteDrive(id);

        return "Placement drive deleted successfully";
    }

    // GET OPEN DRIVES
    @GetMapping("/open")
    public List<PlacementDriveResponse> getOpenDrives() {
        return driveService.getOpenDrives();
    }

    // SEARCH DRIVES
    @GetMapping("/search")
    public List<PlacementDriveResponse> searchDrives(
            @RequestParam String title) {

        return driveService.searchDrives(title);
    }

    // CHECK LOGGED-IN STUDENT ELIGIBILITY
    @GetMapping("/{id}/eligibility")
    public EligibilityResponse checkEligibility(
            @PathVariable Long id,
            HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        if (studentId == null) {
            throw new RuntimeException("Please login first");
        }

        return driveService.checkEligibility(id, studentId);
    }
}