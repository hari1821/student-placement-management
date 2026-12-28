package com.mits.student_placment.dto;

public class StudentResponse {

    private Long id;
    private String fullName;
    private String rollNumber;
    private String email;
    private String department;
    private String phone;
    private Integer graduationYear;
    private Double cgpa;
    private Integer backlogs;
    private String skills;
    private String linkedinUrl;
    private String githubUrl;
    private String resumeUrl;

    public StudentResponse(
            Long id,
            String fullName,
            String rollNumber,
            String email,
            String department,
            String phone,
            Integer graduationYear,
            Double cgpa,
            Integer backlogs,
            String skills,
            String linkedinUrl,
            String githubUrl,
            String resumeUrl) {

        this.id = id;
        this.fullName = fullName;
        this.rollNumber = rollNumber;
        this.email = email;
        this.department = department;
        this.phone = phone;
        this.graduationYear = graduationYear;
        this.cgpa = cgpa;
        this.backlogs = backlogs;
        this.skills = skills;
        this.linkedinUrl = linkedinUrl;
        this.githubUrl = githubUrl;
        this.resumeUrl = resumeUrl;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public String getPhone() {
        return phone;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public Integer getBacklogs() {
        return backlogs;
    }

    public String getSkills() {
        return skills;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public String getResumeUrl() {
        return resumeUrl;
    }
}