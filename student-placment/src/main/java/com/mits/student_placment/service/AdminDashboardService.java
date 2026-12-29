package com.mits.student_placment.service;

import com.mits.student_placment.dto.DashboardStatsResponse;
import com.mits.student_placment.model.ApplicationStatus;

import com.mits.student_placment.repository.StudentRepository;
import com.mits.student_placment.repository.CompanyRepository;
import com.mits.student_placment.repository.PlacementDriveRepository;
import com.mits.student_placment.repository.PlacementApplicationRepository;

import org.springframework.stereotype.Service;

@Service
public class AdminDashboardService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementDriveRepository driveRepository;
    private final PlacementApplicationRepository applicationRepository;

    public AdminDashboardService(
            StudentRepository studentRepository,
            CompanyRepository companyRepository,
            PlacementDriveRepository driveRepository,
            PlacementApplicationRepository applicationRepository) {

        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
    }

    public DashboardStatsResponse getDashboardStats() {

        long totalStudents = studentRepository.count();

        long totalCompanies = companyRepository.count();

        long totalDrives = driveRepository.count();

        long openDrives =
                driveRepository.countByStatusIgnoreCase("OPEN");

        long totalApplications = applicationRepository.count();

        long applied = applicationRepository.countByStatus(
                ApplicationStatus.APPLIED);

        long shortlisted = applicationRepository.countByStatus(
                ApplicationStatus.SHORTLISTED);

        long rejected = applicationRepository.countByStatus(
                ApplicationStatus.REJECTED);

        long selected = applicationRepository.countByStatus(
                ApplicationStatus.SELECTED);

        return new DashboardStatsResponse(
                totalStudents,
                totalCompanies,
                totalDrives,
                openDrives,
                totalApplications,
                applied,
                shortlisted,
                rejected,
                selected
        );
    }
}