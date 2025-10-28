package com.agentapp.domain.entity;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

/**
 * ToolMetadata contains metadata information about a tool.
 * Includes capabilities, health status, and configuration.
 */
public class ToolMetadata {
    private String id;
    private String name;
    private String description;
    private String version;
    private String author;
    private List<String> capabilities;
    private Map<String, String> parameters;
    private ToolHealthStatus healthStatus;
    private LocalDateTime createdAt;
    private LocalDateTime lastHealthCheck;
    private Map<String, Object> properties;
    private boolean enabled;

    public ToolMetadata() {
        this.id = UUID.randomUUID().toString();
        this.capabilities = new ArrayList<>();
        this.parameters = new HashMap<>();
        this.properties = new HashMap<>();
        this.createdAt = LocalDateTime.now();
        this.healthStatus = ToolHealthStatus.HEALTHY;
        this.enabled = true;
    }

    public ToolMetadata(String id, String name, String description, String version, String author, 
                       List<String> capabilities, Map<String, String> parameters, ToolHealthStatus healthStatus,
                       LocalDateTime createdAt, LocalDateTime lastHealthCheck, Map<String, Object> properties,
                       boolean enabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.version = version;
        this.author = author;
        this.capabilities = capabilities != null ? new ArrayList<>(capabilities) : new ArrayList<>();
        this.parameters = parameters != null ? new HashMap<>(parameters) : new HashMap<>();
        this.healthStatus = healthStatus != null ? healthStatus : ToolHealthStatus.HEALTHY;
        this.createdAt = createdAt;
        this.lastHealthCheck = lastHealthCheck;
        this.properties = properties != null ? new HashMap<>(properties) : new HashMap<>();
        this.enabled = enabled;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    
    public List<String> getCapabilities() { return capabilities; }
    public void setCapabilities(List<String> capabilities) { this.capabilities = capabilities; }
    
    public Map<String, String> getParameters() { return parameters; }
    public void setParameters(Map<String, String> parameters) { this.parameters = parameters; }
    
    public ToolHealthStatus getHealthStatus() { return healthStatus; }
    public void setHealthStatus(ToolHealthStatus healthStatus) { this.healthStatus = healthStatus; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getLastHealthCheck() { return lastHealthCheck; }
    public void setLastHealthCheck(LocalDateTime lastHealthCheck) { this.lastHealthCheck = lastHealthCheck; }
    
    public Map<String, Object> getProperties() { return properties; }
    public void setProperties(Map<String, Object> properties) { this.properties = properties; }
    
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    /**
     * Creates a new ToolMetadata instance.
     */
    public static ToolMetadata create(String name, String description, List<String> capabilities) {
        ToolMetadata metadata = new ToolMetadata();
        metadata.setName(name);
        metadata.setDescription(description);
        metadata.setCapabilities(capabilities != null ? new ArrayList<>(capabilities) : new ArrayList<>());
        metadata.setVersion("1.0.0");
        return metadata;
    }

    /**
     * Creates a new ToolMetadata instance.
     */
    public static ToolMetadata create(String name, String description) {
        return create(name, description, new ArrayList<>());
    }

    /**
     * Adds a capability to the metadata.
     */
    public void addCapability(String capability) {
        if (capabilities == null) {
            capabilities = new ArrayList<>();
        }
        if (!capabilities.contains(capability)) {
            capabilities.add(capability);
        }
    }

    /**
     * Checks if the tool has a specific capability.
     */
    public boolean hasCapability(String capability) {
        return capabilities != null && capabilities.contains(capability);
    }

    /**
     * Adds a parameter definition to the metadata.
     */
    public void addParameter(String key, String description) {
        if (parameters == null) {
            parameters = new HashMap<>();
        }
        parameters.put(key, description);
    }

    /**
     * Adds a property to the metadata.
     */
    public void addProperty(String key, Object value) {
        if (properties == null) {
            properties = new HashMap<>();
        }
        properties.put(key, value);
    }

    /**
     * Gets a property value by key.
     */
    public Object getProperty(String key) {
        return properties != null ? properties.get(key) : null;
    }
    
    /**
     * Checks if the tool is healthy and available.
     */
    public boolean isHealthy() {
        return enabled && healthStatus == ToolHealthStatus.HEALTHY;
    }
    
    /**
     * Updates the health status.
     */
    public void updateHealthStatus(ToolHealthStatus status) {
        this.healthStatus = status;
        this.lastHealthCheck = LocalDateTime.now();
    }

    /**
     * Tool health status enumeration.
     */
    public enum ToolHealthStatus {
        HEALTHY,
        DEGRADED,
        UNHEALTHY,
        UNKNOWN
    }
}