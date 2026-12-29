package com.mits.student_placment.dto;

import com.mits.student_placment.model.ApplicationStatus;
import java.time.LocalDateTime;

public class ApplicationResponse {

    private Long id;
    private String studentName;
    private String rollNumber;
    private String jobTitle;
    private String companyName;
    private Double packageLpa;
    private LocalDateTime applicationDate;
    private ApplicationStatus status;

    public ApplicationResponse() {
    }

    public ApplicationResponse(Long id, String studentName,
            String rollNumber, String jobTitle, String companyName,
            Double packageLpa, LocalDateTime applicationDate,
            ApplicationStatus status) {

        this.id = id;
        this.studentName = studentName;
        this.rollNumber = rollNumber;
        this.jobTitle = jobTitle;
        this.companyName = companyName;
        this.packageLpa = packageLpa;
        this.applicationDate = applicationDate;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public Double getPackageLpa() {
        return packageLpa;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }

    public ApplicationStatus getStatus() {
        return status;
    }
}