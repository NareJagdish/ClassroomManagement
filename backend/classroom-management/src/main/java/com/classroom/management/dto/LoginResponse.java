package com.classroom.management.dto;

public class LoginResponse {

    private String message;
    private String token;
    private Long staffId;
    private String employeeCode;
    private String staffName;
    private String email;
    private String role;
    private String status;

    public LoginResponse(
            String message,
            String token,
            Long staffId,
            String employeeCode,
            String staffName,
            String email,
            String role,
            String status
    ) {
        this.message = message;
        this.token = token;
        this.staffId = staffId;
        this.employeeCode = employeeCode;
        this.staffName = staffName;
        this.email = email;
        this.role = role;
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public Long getStaffId() {
        return staffId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public String getStaffName() {
        return staffName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }
}