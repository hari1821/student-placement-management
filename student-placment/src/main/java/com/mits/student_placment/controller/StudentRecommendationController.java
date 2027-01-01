package com.mits.student_placment.controller;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mits.student_placment.dto.PlacementDriveResponse;
import com.mits.student_placment.dto.EligibilityResponse;
import com.mits.student_placment.service.PlacementDriveService;
import com.mits.student_placment.service.PlacementApplicationService;

@RestController
@RequestMapping("/api/students/me")
public class StudentRecommendationController {

    private final PlacementDriveService driveService;
    private final PlacementApplicationService applicationService;

    public StudentRecommendationController(
            PlacementDriveService driveService,
            PlacementApplicationService applicationService) {

        this.driveService = driveService;
        this.applicationService = applicationService;
    }

    @GetMapping("/recommended-drives")
    public ResponseEntity<?> getRecommendedDrives(HttpSession session) {

        Long studentId = (Long) session.getAttribute("studentId");

        if (studentId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please login first"));
        }

        List<PlacementDriveResponse> allOpenDrives =
                driveService.getOpenDrives();

        List<PlacementDriveResponse> recommendations =
                allOpenDrives.stream()
                        .filter(drive -> {

                            EligibilityResponse eligibility =
                                    driveService.checkEligibility(
                                            drive.getId(),
                                            studentId
                                    );

                            return eligibility.isEligible();

                        })
                        .toList();

        return ResponseEntity.ok(recommendations);
    }
}