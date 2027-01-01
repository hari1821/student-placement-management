package com.mits.student_placment.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mits.student_placment.dto.ApplicationResponse;
import com.mits.student_placment.model.student;
import com.mits.student_placment.model.PlacementDrive;
import com.mits.student_placment.model.PlacementApplication;
import com.mits.student_placment.model.ApplicationStatus;

import com.mits.student_placment.repository.StudentRepository;
import com.mits.student_placment.repository.PlacementDriveRepository;
import com.mits.student_placment.repository.PlacementApplicationRepository;

@Service
public class PlacementApplicationService {

    private final StudentRepository studentRepository;
    private final PlacementDriveRepository driveRepository;
    private final PlacementApplicationRepository applicationRepository;
    private final PlacementDriveService driveService;
    private final EmailNotificationService emailNotificationService;

    public PlacementApplicationService(
            StudentRepository studentRepository,
            PlacementDriveRepository driveRepository,
            PlacementApplicationRepository applicationRepository,
            PlacementDriveService driveService,
            EmailNotificationService emailNotificationService) {

        this.studentRepository = studentRepository;
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
        this.driveService = driveService;
        this.emailNotificationService = emailNotificationService;
    }

    // ==========================================
    // APPLY FOR A PLACEMENT DRIVE
    // ==========================================

    @Transactional
    public ApplicationResponse applyForDrive(Long studentId, Long driveId) {

        student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() ->
                        new RuntimeException("Placement drive not found"));

        // Check duplicate application
        boolean alreadyApplied =
                applicationRepository
                        .existsByStudent_IdAndPlacementDrive_Id(
                                studentId, driveId);

        if (alreadyApplied) {
            throw new IllegalArgumentException(
                    "You have already applied for this drive");
        }

        // Check eligibility
        boolean eligible =
                driveService.checkEligibility(driveId, studentId)
                        .isEligible();

        if (!eligible) {
            throw new IllegalArgumentException(
                    "You are not eligible for this placement drive");
        }

        // Create application
        PlacementApplication application =
                new PlacementApplication();

        application.setStudent(student);
        application.setPlacementDrive(drive);
        application.setApplicationDate(LocalDateTime.now());
        application.setStatus(ApplicationStatus.APPLIED);

        PlacementApplication savedApplication =
                applicationRepository.save(application);

        // Send confirmation email
        emailNotificationService.sendApplicationConfirmation(
                student.getEmail(),
                student.getFullName(),
                drive.getJobTitle()
        );

        return convertToResponse(savedApplication);
    }

    // ==========================================
    // GET STUDENT'S APPLICATIONS
    // ==========================================

    public List<ApplicationResponse> getMyApplications(Long studentId) {

        List<PlacementApplication> applications =
                applicationRepository
                        .findByStudent_IdOrderByApplicationDateDesc(
                                studentId);

        return applications.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // ==========================================
    // GET ALL APPLICATIONS (ADMIN)
    // ==========================================

    public List<ApplicationResponse> getAllApplications() {

        return applicationRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // ==========================================
    // UPDATE APPLICATION STATUS (ADMIN)
    // ==========================================

    @Transactional
    public ApplicationResponse updateStatus(
            Long applicationId,
            ApplicationStatus status) {

        PlacementApplication application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Application not found"));

        application.setStatus(status);

        PlacementApplication updatedApplication =
                applicationRepository.save(application);

        // Send status update email
        emailNotificationService.sendStatusNotification(
                updatedApplication.getStudent().getEmail(),
                updatedApplication.getStudent().getFullName(),
                updatedApplication.getPlacementDrive().getJobTitle(),
                updatedApplication.getStatus().name()
        );

        return convertToResponse(updatedApplication);
    }

    // ==========================================
    // CONVERT ENTITY TO RESPONSE DTO
    // ==========================================

    private ApplicationResponse convertToResponse(
            PlacementApplication application) {

        return new ApplicationResponse(
                application.getId(),
                application.getStudent().getFullName(),
                application.getStudent().getRollNumber(),
                application.getPlacementDrive().getJobTitle(),
                application.getPlacementDrive()
                        .getCompany().getCompanyName(),
                application.getPlacementDrive().getPackageLpa(),
                application.getApplicationDate(),
                application.getStatus()
        );
    }
}