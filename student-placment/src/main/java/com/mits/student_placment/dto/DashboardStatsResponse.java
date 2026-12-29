package com.mits.student_placment.dto;

public class DashboardStatsResponse {

    private long totalStudents;
    private long totalCompanies;
    private long totalDrives;
    private long openDrives;

    private long totalApplications;
    private long appliedApplications;
    private long shortlistedApplications;
    private long rejectedApplications;
    private long selectedApplications;

    public DashboardStatsResponse(
            long totalStudents,
            long totalCompanies,
            long totalDrives,
            long openDrives,
            long totalApplications,
            long appliedApplications,
            long shortlistedApplications,
            long rejectedApplications,
            long selectedApplications) {

        this.totalStudents = totalStudents;
        this.totalCompanies = totalCompanies;
        this.totalDrives = totalDrives;
        this.openDrives = openDrives;
        this.totalApplications = totalApplications;
        this.appliedApplications = appliedApplications;
        this.shortlistedApplications = shortlistedApplications;
        this.rejectedApplications = rejectedApplications;
        this.selectedApplications = selectedApplications;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public long getTotalCompanies() {
        return totalCompanies;
    }

    public long getTotalDrives() {
        return totalDrives;
    }

    public long getOpenDrives() {
        return openDrives;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public long getAppliedApplications() {
        return appliedApplications;
    }

    public long getShortlistedApplications() {
        return shortlistedApplications;
    }

    public long getRejectedApplications() {
        return rejectedApplications;
    }

    public long getSelectedApplications() {
        return selectedApplications;
    }
}