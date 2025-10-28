package com.agentapp.presentation.dto;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Response DTO for detailed health check with component status.
 */
public class DetailedHealthResponse {
    
    private String status;
    private Map<String, ComponentHealthStatus> components;
    private LocalDateTime timestamp;
    
    // Constructors
    public DetailedHealthResponse() {
        this.components = new HashMap<>();
        this.timestamp = LocalDateTime.now();
    }
    
    public DetailedHealthResponse(String status, Map<String, ComponentHealthStatus> components) {
        this.status = status;
        this.components = components != null ? components : new HashMap<>();
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters and Setters
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Map<String, ComponentHealthStatus> getComponents() {
        return components;
    }
    
    public void setComponents(Map<String, ComponentHealthStatus> components) {
        this.components = components;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public void addComponent(String name, ComponentHealthStatus status) {
        if (this.components == null) {
            this.components = new HashMap<>();
        }
        this.components.put(name, status);
    }
    
    /**
     * Component health status nested class.
     */
    public static class ComponentHealthStatus {
        private String status;
        private Map<String, Object> details;
        private LocalDateTime lastChecked;
        
        public ComponentHealthStatus() {
            this.details = new HashMap<>();
        }
        
        public ComponentHealthStatus(String status) {
            this.status = status;
            this.details = new HashMap<>();
            this.lastChecked = LocalDateTime.now();
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
        
        public Map<String, Object> getDetails() {
            return details;
        }
        
        public void setDetails(Map<String, Object> details) {
            this.details = details;
        }
        
        public LocalDateTime getLastChecked() {
            return lastChecked;
        }
        
        public void setLastChecked(LocalDateTime lastChecked) {
            this.lastChecked = lastChecked;
        }
        
        public void addDetail(String key, Object value) {
            if (this.details == null) {
                this.details = new HashMap<>();
            }
            this.details.put(key, value);
        }
    }
}

