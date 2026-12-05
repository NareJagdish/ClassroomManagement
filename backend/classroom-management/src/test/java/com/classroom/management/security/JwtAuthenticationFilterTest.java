package com.classroom.management.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import com.classroom.management.entity.Staff;
import com.classroom.management.repository.StaffRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

class JwtAuthenticationFilterTest {

    private static final String EMAIL = "staff@example.edu";
    private static final String TOKEN = "valid-token";

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void inactiveStaffDetailsRemainEnabledForLogin() {
        StaffRepository staffRepository = mock(StaffRepository.class);
        when(staffRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(staff(Staff.Status.NON_ACTIVE)));

        UserDetails userDetails =
                new CustomUserDetailsService(staffRepository)
                        .loadUserByUsername(EMAIL);

        assertTrue(userDetails.isEnabled());
    }

    @Test
    void inactiveStaffCanAuthenticateButCannotUseApi()
            throws IOException, ServletException {
        JwtService jwtService = mock(JwtService.class);
        StaffRepository staffRepository = mock(StaffRepository.class);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                jwtService,
                staffRepository
        );

        when(jwtService.isTokenValid(TOKEN)).thenReturn(true);
        when(jwtService.extractEmail(TOKEN)).thenReturn(EMAIL);
        when(staffRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(staff(Staff.Status.NON_ACTIVE)));

        MockHttpServletRequest request = requestWithToken();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals(403, response.getStatus());
        assertTrue(response.getContentAsString().contains(
                "Inactive staff members cannot perform this operation"));
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void activeStaffAreAuthenticatedAndContinueToApi()
            throws IOException, ServletException {
        JwtService jwtService = mock(JwtService.class);
        StaffRepository staffRepository = mock(StaffRepository.class);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                jwtService,
                staffRepository
        );

        when(jwtService.isTokenValid(TOKEN)).thenReturn(true);
        when(jwtService.extractEmail(TOKEN)).thenReturn(EMAIL);
        when(staffRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(staff(Staff.Status.ACTIVE)));

        MockHttpServletRequest request = requestWithToken();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertTrue(SecurityContextHolder.getContext()
                .getAuthentication().isAuthenticated());
        verify(chain).doFilter(request, response);
    }

    private MockHttpServletRequest requestWithToken() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + TOKEN);
        return request;
    }

    private Staff staff(Staff.Status status) {
        return Staff.builder()
                .email(EMAIL)
                .passwordHash("encoded-password")
                .role(Staff.Role.TEACHING)
                .status(status)
                .build();
    }
}
