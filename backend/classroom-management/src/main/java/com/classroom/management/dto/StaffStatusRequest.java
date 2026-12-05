package com.classroom.management.dto;

import jakarta.validation.constraints.NotNull;

public class StaffStatusRequest {

    @NotNull(message = "Status is required")
    private String status;

    public StaffStatusRequest() {
    }

    public StaffStatusRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}