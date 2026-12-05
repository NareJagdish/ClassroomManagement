package com.classroom.management.dto;

public class StaffResponse {

    private Long staffId;
    private String employeeCode;
    private String staffName;
    private String email;
    private String phone;
    private String role;
    private Long departmentId;
    private String status;

    public StaffResponse() {
    }

    public StaffResponse(
            Long staffId,
            String employeeCode,
            String staffName,
            String email,
            String phone,
            String role,
            Long departmentId,
            String status
    ) {
        this.staffId = staffId;
        this.employeeCode = employeeCode;
        this.staffName = staffName;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.departmentId = departmentId;
        this.status = status;
    }

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}