package com.mits.student_placment.dto;

public class EligibilityResponse {

    private boolean eligible;

    private String message;

    public EligibilityResponse(boolean eligible, String message) {
        this.eligible = eligible;
        this.message = message;
    }

    public boolean isEligible() {
        return eligible;
    }

    public String getMessage() {
        return message;
    }
}