package com.mits.student_placment.service;

import com.mits.student_placment.dto.ApplicationResponse;
import com.mits.student_placment.model.*;
import com.mits.student_placment.repository.*;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PlacementApplicationService {

    private final PlacementApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final PlacementDriveRepository driveRepository;
    private final PlacementDriveService driveService;

    public PlacementApplicationService(
            PlacementApplicationRepository applicationRepository,
            StudentRepository studentRepository,
            PlacementDriveRepository driveRepository,
            PlacementDriveService driveService) {

        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.driveRepository = driveRepository;
        this.driveService = driveService;
    }

    // Apply for a placement drive
    public ApplicationResponse applyForDrive(Long studentId, Long driveId) {

        student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new RuntimeException("Placement drive not found"));

        if (applicationRepository
                .existsByStudent_IdAndPlacementDrive_Id(studentId, driveId)) {

            throw new RuntimeException("You have already applied for this drive");
        }

        var eligibility = driveService.checkEligibility(driveId, studentId);

        if (!eligibility.isEligible()) {
            throw new RuntimeException(eligibility.getMessage());
        }

        PlacementApplication application = new PlacementApplication();

        application.setStudent(student);
        application.setPlacementDrive(drive);
        application.setApplicationDate(LocalDateTime.now());
        application.setStatus(ApplicationStatus.APPLIED);

        PlacementApplication saved =
                applicationRepository.save(application);

        return convertToResponse(saved);
    }

    // Get applications of a particular student
    public List<ApplicationResponse> getMyApplications(Long studentId) {

        if (!studentRepository.existsById(studentId)) {
            throw new RuntimeException("Student not found");
        }

        return applicationRepository
                .findByStudent_IdOrderByApplicationDateDesc(studentId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Admin: Get all applications
    public List<ApplicationResponse> getAllApplications() {

        return applicationRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Admin: Update application status
    public ApplicationResponse updateStatus(
            Long applicationId, ApplicationStatus status) {

        PlacementApplication application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new RuntimeException("Application not found"));

        application.setStatus(status);

        PlacementApplication updated =
                applicationRepository.save(application);

        return convertToResponse(updated);
    }

    // Convert entity into response DTO
    private ApplicationResponse convertToResponse(
            PlacementApplication application) {

        return new ApplicationResponse(
                application.getId(),
                application.getStudent().getFullName(),
                application.getStudent().getRollNumber(),
                application.getPlacementDrive().getJobTitle(),
                application.getPlacementDrive().getCompany().getCompanyName(),
                application.getPlacementDrive().getPackageLpa(),
                application.getApplicationDate(),
                application.getStatus()
        );
    }
}