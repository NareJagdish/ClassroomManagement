package com.classroom.management.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.classroom.management.dto.LoginRequest;
import com.classroom.management.dto.LoginResponse;
import com.classroom.management.dto.StaffRegistrationRequest;
import com.classroom.management.dto.StaffResponse;
import com.classroom.management.entity.Staff;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.StaffRepository;
import com.classroom.management.security.AuthenticationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authenticationService;
    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            AuthenticationService authenticationService,
            StaffRepository staffRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.authenticationService = authenticationService;
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest loginRequest
    ) {
        return ResponseEntity.ok(
                authenticationService.login(loginRequest)
        );
    }

    @PostMapping("/register")
    public ResponseEntity<StaffResponse> register(
            @Valid @RequestBody StaffRegistrationRequest request
    ) {
        if (staffRepository.findByEmail(request.getEmail()).isPresent()) {
        	throw new BadRequestException("Email already registered");
        }

        if (staffRepository.findByPhone(request.getPhone()).isPresent()) {
        	throw new BadRequestException("Phone number already registered");
        }

        Staff staff = new Staff();

        staff.setStaffName(request.getStaffName());
        staff.setEmail(request.getEmail());
        staff.setPhone(request.getPhone());
        staff.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        staff.setRole(Staff.Role.valueOf(request.getRole()));
        staff.setStatus(Staff.Status.NON_ACTIVE);
        staff.setDepartmentId(request.getDepartmentId());

        Staff savedStaff = staffRepository.save(staff);

        StaffResponse response = new StaffResponse(
                savedStaff.getStaffId(),
                savedStaff.getEmployeeCode(),
                savedStaff.getStaffName(),
                savedStaff.getEmail(),
                savedStaff.getPhone(),
                savedStaff.getRole().name(),
                savedStaff.getDepartmentId(),
                savedStaff.getStatus().name()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}