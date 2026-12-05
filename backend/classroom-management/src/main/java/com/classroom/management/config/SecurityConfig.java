package com.classroom.management.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.classroom.management.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )
            .exceptionHandling(exception ->
            exception
                .authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())
        )

            .authorizeHttpRequests(auth -> auth
            	    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/departments").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/departments/**").authenticated()
            	    .requestMatchers("/api/departments/**").hasRole("ADMIN")
            	    
                    .requestMatchers(HttpMethod.GET, "/api/programs/**").authenticated()
            	    .requestMatchers("/api/programs/**").hasRole("ADMIN")
            	    
                    .requestMatchers(HttpMethod.GET, "/api/program-years/**").authenticated()
            	    .requestMatchers("/api/program-years/**").hasRole("ADMIN")
            	    
                    .requestMatchers(HttpMethod.GET, "/api/academic-years/**").authenticated()
            	    .requestMatchers("/api/academic-years/**").hasRole("ADMIN")
            	    
                    .requestMatchers(HttpMethod.GET, "/api/semesters/**").authenticated()
            	    .requestMatchers("/api/semesters/**").hasRole("ADMIN")
            	    
                    .requestMatchers(HttpMethod.GET, "/api/classrooms/**").authenticated()
            	    .requestMatchers("/api/classrooms/**").hasRole("ADMIN")
            	    
                    .requestMatchers(HttpMethod.GET, "/api/practical-labs/**").authenticated()
            	    .requestMatchers("/api/practical-labs/**").hasRole("ADMIN")
            	    
                    .requestMatchers(HttpMethod.GET, "/api/courses/**").authenticated()
            	    .requestMatchers("/api/courses/**").hasRole("ADMIN")
            	    
                    .requestMatchers(HttpMethod.GET, "/api/teaching-assignments/**").authenticated()
            	    .requestMatchers("/api/teaching-assignments/**").hasRole("ADMIN")
            	    
                    .requestMatchers(HttpMethod.GET, "/api/weekly-schedules/**").authenticated()
            	    .requestMatchers("/api/weekly-schedules/**").hasRole("ADMIN")
            	    
            	    .requestMatchers("/api/class-sessions/**").authenticated()
//            	    .requestMatchers(HttpMethod.GET, "/api/class-sessions/**").permitAll()
//            	    .requestMatchers("/api/class-sessions/**").hasRole("ADMIN")
            	    
                    .requestMatchers(HttpMethod.GET, "/api/session-releases/**").authenticated()
            	    .requestMatchers("/api/session-releases/**").hasRole("ADMIN")
            	    
            	    .requestMatchers(HttpMethod.GET, "/api/audit-logs/**").hasRole("ADMIN")
            	    .requestMatchers("/api/audit-logs/**").hasRole("ADMIN")
            	    
            	    .requestMatchers(HttpMethod.GET, "/api/bookings/**").authenticated()
            	    .requestMatchers("/api/bookings/**").authenticated()
            	    
            	    .requestMatchers("/api/staff/**").hasRole("ADMIN")
            	    .anyRequest().authenticated()
            	)

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }
    
    
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":401,\"message\":\"Authentication required\"}"
            );
        };
    }
    
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":403,\"message\":\"Access denied\"}"
            );
        };
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("*")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}