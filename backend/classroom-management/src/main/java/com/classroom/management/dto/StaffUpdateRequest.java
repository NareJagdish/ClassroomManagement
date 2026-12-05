
package com.classroom.management.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StaffUpdateRequest {

    private String employeeCode;

    private String staffName;

    private String email;

    private String phone;

    private Long departmentId;
}
