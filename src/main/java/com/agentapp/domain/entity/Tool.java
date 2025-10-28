package com.agentapp.domain.entity;

import com.agentapp.domain.valueobject.ToolResult;

import java.util.Map;
import java.util.UUID;

/**
 * Domain entity representing a tool that the agent can use.
 * 
 * Tools are the means by which the agent can act upon the world,
 * executing operations and retrieving information.
 */
public abstract class Tool {
    
    private final UUID id;
    private final String name;
    private final String description;
    private final String version;
    private final boolean enabled;
    
    protected Tool(String name, String description, String version) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.description = description;
        this.version = version;
        this.enabled = true;
    }
    
    /**
     * Executes the tool with the given parameters.
     * 
     * @param parameters the parameters for tool execution
     * @return the result of the tool execution
     */
    public abstract ToolResult execute(Map<String, Object> parameters);
    
    /**
     * Validates the parameters before execution.
     * 
     * @param parameters the parameters to validate
     * @return true if parameters are valid
     */
    public abstract boolean validateParameters(Map<String, Object> parameters);
    
    /**
     * Gets the tool's capabilities.
     * 
     * @return array of capability strings
     */
    public abstract String[] getCapabilities();
    
    /**
     * Checks if the tool is available for execution.
     * 
     * @return true if the tool is available
     */
    public boolean isAvailable() {
        return enabled;
    }
    
    // Getters
    public UUID getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getVersion() {
        return version;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    @Override
    public String toString() {
        return "Tool{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", version='" + version + '\'' +
                ", enabled=" + enabled +
                '}';
    }
}
