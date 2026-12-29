package com.mits.student_placment.dto;

import java.time.LocalDate;

public class PlacementDriveResponse {

    private Long id;
    private String jobTitle;
    private String description;
    private Double packageLpa;
    private Double minimumCgpa;
    private String allowedDepartment;
    private Integer maxBacklogs;
    private LocalDate applicationDeadline;
    private String status;
    private Long companyId;
    private String companyName;

    public PlacementDriveResponse(
            Long id,
            String jobTitle,
            String description,
            Double packageLpa,
            Double minimumCgpa,
            String allowedDepartment,
            Integer maxBacklogs,
            LocalDate applicationDeadline,
            String status,
            Long companyId,
            String companyName) {

        this.id = id;
        this.jobTitle = jobTitle;
        this.description = description;
        this.packageLpa = packageLpa;
        this.minimumCgpa = minimumCgpa;
        this.allowedDepartment = allowedDepartment;
        this.maxBacklogs = maxBacklogs;
        this.applicationDeadline = applicationDeadline;
        this.status = status;
        this.companyId = companyId;
        this.companyName = companyName;
    }

    public Long getId() {
        return id;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getDescription() {
        return description;
    }

    public Double getPackageLpa() {
        return packageLpa;
    }

    public Double getMinimumCgpa() {
        return minimumCgpa;
    }

    public String getAllowedDepartment() {
        return allowedDepartment;
    }

    public Integer getMaxBacklogs() {
        return maxBacklogs;
    }

    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }

    public String getStatus() {
        return status;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public String getCompanyName() {
        return companyName;
    }
}