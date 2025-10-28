package com.agentapp.presentation.dto;

import java.time.LocalDateTime;

/**
 * Response DTO for health check.
 */
public class HealthResponse {
    
    private String status; // UP, DOWN, DEGRADED
    private LocalDateTime timestamp;
    
    // Constructors
    public HealthResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    public HealthResponse(String status) {
        this.status = status;
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}

