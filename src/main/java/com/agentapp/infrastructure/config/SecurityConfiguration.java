package com.agentapp.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the Agent Application.
 * For MVP, all endpoints are permitted without authentication.
 * In production, this should be enhanced with proper authentication and authorization.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disable CSRF for MVP
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/v1/**").permitAll() // Allow all API endpoints
                .requestMatchers("/actuator/**").permitAll() // Allow actuator endpoints
                .requestMatchers("/swagger-ui/**").permitAll() // Allow Swagger UI
                .requestMatchers("/v3/api-docs/**").permitAll() // Allow OpenAPI docs
                .anyRequest().permitAll() // Allow all other requests for MVP
            );
        
        return http.build();
    }
}

