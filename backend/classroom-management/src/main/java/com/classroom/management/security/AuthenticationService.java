package com.classroom.management.security;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.classroom.management.dto.LoginRequest;
import com.classroom.management.dto.LoginResponse;
import com.classroom.management.entity.Staff;
import com.classroom.management.repository.StaffRepository;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final StaffRepository staffRepository;
    private final JwtService jwtService;

    public AuthenticationService(
            AuthenticationManager authenticationManager,
            StaffRepository staffRepository,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.staffRepository = staffRepository;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest loginRequest) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                loginRequest.getEmail(),
                                loginRequest.getPassword()
                        )
                );

        Staff staff = staffRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new RuntimeException("Staff not found")
        );

        String token = jwtService.generateToken(
                staff.getEmail(),
                staff.getRole().name()
        );

        return new LoginResponse(
                "Login successful",
                token,
                staff.getStaffId(),
                staff.getEmployeeCode(),
                staff.getStaffName(),
                staff.getEmail(),
                staff.getRole().name(),
                staff.getStatus().name()
        );
    }
}