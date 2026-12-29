package com.mits.student_placment.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mits.student_placment.dto.PlacementDriveRequest;
import com.mits.student_placment.dto.PlacementDriveResponse;
import com.mits.student_placment.model.Company;
import com.mits.student_placment.model.PlacementDrive;
import com.mits.student_placment.repository.CompanyRepository;
import com.mits.student_placment.repository.PlacementDriveRepository;
import java.time.LocalDate;

import com.mits.student_placment.dto.EligibilityResponse;
import com.mits.student_placment.model.student;
import com.mits.student_placment.repository.StudentRepository;

@Service
@Transactional
public class PlacementDriveService {

    private final PlacementDriveRepository driveRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;

    public PlacementDriveService(
        PlacementDriveRepository driveRepository,
        CompanyRepository companyRepository,
        StudentRepository studentRepository) {

    this.driveRepository = driveRepository;
    this.companyRepository = companyRepository;
    this.studentRepository = studentRepository;
}

    // CREATE DRIVE
    public PlacementDriveResponse addDrive(
            PlacementDriveRequest request) {

        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() ->
                        new RuntimeException("Company not found"));

        PlacementDrive drive = new PlacementDrive();

        drive.setJobTitle(request.getJobTitle());
        drive.setDescription(request.getDescription());
        drive.setPackageLpa(request.getPackageLpa());
        drive.setMinimumCgpa(request.getMinimumCgpa());
        drive.setAllowedDepartment(request.getAllowedDepartment());
        drive.setMaxBacklogs(request.getMaxBacklogs());
        drive.setApplicationDeadline(request.getApplicationDeadline());
        drive.setStatus(request.getStatus());
        drive.setCompany(company);

        PlacementDrive savedDrive = driveRepository.save(drive);

        return convertToResponse(savedDrive);
    }

    // GET ALL DRIVES
    @Transactional(readOnly = true)
    public List<PlacementDriveResponse> getAllDrives() {

        return driveRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET DRIVE BY ID
    @Transactional(readOnly = true)
    public PlacementDriveResponse getDriveById(Long id) {

        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Placement drive not found"));

        return convertToResponse(drive);
    }

    // UPDATE DRIVE
    public PlacementDriveResponse updateDrive(
            Long id,
            PlacementDriveRequest request) {

        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Placement drive not found"));

        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() ->
                        new RuntimeException("Company not found"));

        drive.setJobTitle(request.getJobTitle());
        drive.setDescription(request.getDescription());
        drive.setPackageLpa(request.getPackageLpa());
        drive.setMinimumCgpa(request.getMinimumCgpa());
        drive.setAllowedDepartment(request.getAllowedDepartment());
        drive.setMaxBacklogs(request.getMaxBacklogs());
        drive.setApplicationDeadline(request.getApplicationDeadline());
        drive.setStatus(request.getStatus());
        drive.setCompany(company);

        PlacementDrive updatedDrive = driveRepository.save(drive);

        return convertToResponse(updatedDrive);
    }

    // DELETE DRIVE
    public void deleteDrive(Long id) {

        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Placement drive not found"));

        driveRepository.delete(drive);
    }

    // GET OPEN DRIVES
    @Transactional(readOnly = true)
    public List<PlacementDriveResponse> getOpenDrives() {

        return driveRepository.findByStatusIgnoreCase("OPEN")
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // SEARCH DRIVES
    @Transactional(readOnly = true)
    public List<PlacementDriveResponse> searchDrives(String title) {

        return driveRepository
                .findByJobTitleContainingIgnoreCase(title)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private PlacementDriveResponse convertToResponse(
            PlacementDrive drive) {

        return new PlacementDriveResponse(
                drive.getId(),
                drive.getJobTitle(),
                drive.getDescription(),
                drive.getPackageLpa(),
                drive.getMinimumCgpa(),
                drive.getAllowedDepartment(),
                drive.getMaxBacklogs(),
                drive.getApplicationDeadline(),
                drive.getStatus(),
                drive.getCompany().getId(),
                drive.getCompany().getCompanyName()
        );
    }
    // CHECK STUDENT ELIGIBILITY
@Transactional(readOnly = true)
public EligibilityResponse checkEligibility(Long driveId, Long studentId) {

    PlacementDrive drive = driveRepository.findById(driveId)
            .orElseThrow(() ->
                    new RuntimeException("Placement drive not found"));

    student student = studentRepository.findById(studentId)
            .orElseThrow(() ->
                    new RuntimeException("Student not found"));

    // Check drive status
    if (!"OPEN".equalsIgnoreCase(drive.getStatus())) {
        return new EligibilityResponse(
                false,
                "This placement drive is not open."
        );
    }

    // Check application deadline
    if (drive.getApplicationDeadline() == null ||
            drive.getApplicationDeadline().isBefore(LocalDate.now())) {

        return new EligibilityResponse(
                false,
                "Application deadline has expired."
        );
    }

    // Check CGPA
    if (student.getCgpa() == null ||
            student.getCgpa() < drive.getMinimumCgpa()) {

        return new EligibilityResponse(
                false,
                "Minimum CGPA required is "
                        + drive.getMinimumCgpa()
        );
    }

    // Check department
    if (student.getDepartment() == null ||
            !student.getDepartment().equalsIgnoreCase(
                    drive.getAllowedDepartment())) {

        return new EligibilityResponse(
                false,
                "Your department is not eligible for this drive."
        );
    }

    // Check backlogs
    if (student.getBacklogs() == null ||
            student.getBacklogs() > drive.getMaxBacklogs()) {

        return new EligibilityResponse(
                false,
                "Maximum allowed backlogs are "
                        + drive.getMaxBacklogs()
        );
    }

    return new EligibilityResponse(
            true,
            "Congratulations! You are eligible for this placement drive."
    );
}
}