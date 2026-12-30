package com.mits.student_placment.dto;

import jakarta.validation.constraints.*;

public class StudentProfileRequest {

    @Pattern(regexp = "^[6-9][0-9]{9}$",
             message = "Enter a valid 10-digit mobile number")
    private String phone;

    @Size(max = 50, message = "Department name is too long")
    private String department;

    @Min(value = 2024, message = "Invalid graduation year")
    @Max(value = 2100, message = "Invalid graduation year")
    private Integer graduationYear;

    @DecimalMin(value = "0.0", message = "CGPA cannot be negative")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10")
    private Double cgpa;

    @Min(value = 0, message = "Backlogs cannot be negative")
    private Integer backlogs;

    @Size(max = 1000, message = "Skills description is too long")
    private String skills;

    @Size(max = 500, message = "LinkedIn URL is too long")
    private String linkedinUrl;

    @Size(max = 500, message = "GitHub URL is too long")
    private String githubUrl;

    @Size(max = 1000, message = "Resume URL is too long")
    private String resumeUrl;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }

    public Integer getBacklogs() {
        return backlogs;
    }

    public void setBacklogs(Integer backlogs) {
        this.backlogs = backlogs;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getResumeUrl() {
        return resumeUrl;
    }

    public void setResumeUrl(String resumeUrl) {
        this.resumeUrl = resumeUrl;
    }
}