package com.mits.student_placment.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.*;

public class PlacementDriveRequest {

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description is too long")
    private String description;

    @NotNull(message = "Package is required")
    @DecimalMin(value = "0.1", message = "Package must be greater than zero")
    private Double packageLpa;

    @NotNull(message = "Minimum CGPA is required")
    @DecimalMin(value = "0.0", message = "CGPA cannot be negative")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10")
    private Double minimumCgpa;

    @NotBlank(message = "Department is required")
    private String allowedDepartment;

    @NotNull(message = "Maximum backlogs is required")
    @Min(value = 0, message = "Backlogs cannot be negative")
    private Integer maxBacklogs;

    @NotNull(message = "Application deadline is required")
    @FutureOrPresent(message = "Deadline cannot be in the past")
    private LocalDate applicationDeadline;

    @NotBlank(message = "Drive status is required")
    @Pattern(regexp = "OPEN|CLOSED",
             message = "Status must be OPEN or CLOSED")
    private String status;

    @NotNull(message = "Company ID is required")
    @Positive(message = "Company ID must be positive")
    private Long companyId;

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPackageLpa() {
        return packageLpa;
    }

    public void setPackageLpa(Double packageLpa) {
        this.packageLpa = packageLpa;
    }

    public Double getMinimumCgpa() {
        return minimumCgpa;
    }

    public void setMinimumCgpa(Double minimumCgpa) {
        this.minimumCgpa = minimumCgpa;
    }

    public String getAllowedDepartment() {
        return allowedDepartment;
    }

    public void setAllowedDepartment(String allowedDepartment) {
        this.allowedDepartment = allowedDepartment;
    }

    public Integer getMaxBacklogs() {
        return maxBacklogs;
    }

    public void setMaxBacklogs(Integer maxBacklogs) {
        this.maxBacklogs = maxBacklogs;
    }

    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }

    public void setApplicationDeadline(LocalDate applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }
}