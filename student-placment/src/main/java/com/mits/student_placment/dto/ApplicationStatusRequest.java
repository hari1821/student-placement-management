package com.mits.student_placment.dto;

import com.mits.student_placment.model.ApplicationStatus;

public class ApplicationStatusRequest {

    private ApplicationStatus status;

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }
}