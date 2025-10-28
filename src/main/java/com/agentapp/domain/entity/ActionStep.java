package com.agentapp.domain.entity;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.HashMap;

/**
 * ActionStep represents an individual action that the agent plans to execute.
 * It includes the tool to be used, the action type, and any parameters.
 */
public class ActionStep {
    private String id;
    private String toolName;
    private String actionType; // e.g., "search", "calculate", "read_file"
    private Map<String, Object> parameters;
    private LocalDateTime createdAt;

    // Constructors
    public ActionStep() {
        this.parameters = new HashMap<>();
    }

    public ActionStep(String id, String toolName, String actionType, Map<String, Object> parameters, LocalDateTime createdAt) {
        this.id = id;
        this.toolName = toolName;
        this.actionType = actionType;
        this.parameters = parameters != null ? new HashMap<>(parameters) : new HashMap<>();
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getToolName() { return toolName; }
    public void setToolName(String toolName) { this.toolName = toolName; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public Map<String, Object> getParameters() { return parameters; }
    public void setParameters(Map<String, Object> parameters) { this.parameters = parameters; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /**
     * Creates a new ActionStep.
     */
    public static ActionStep create(String toolName, String actionType, Map<String, Object> parameters) {
        ActionStep step = new ActionStep();
        step.setId(UUID.randomUUID().toString());
        step.setToolName(toolName);
        step.setActionType(actionType);
        step.setParameters(parameters);
        step.setCreatedAt(LocalDateTime.now());
        return step;
    }

    /**
     * Checks if the action step has parameters.
     */
    public boolean hasParameters() {
        return parameters != null && !parameters.isEmpty();
    }

    /**
     * Gets a specific parameter by name.
     */
    public Object getParameter(String name) {
        return parameters != null ? parameters.get(name) : null;
    }

    /**
     * Creates a copy of the ActionStep.
     */
    public ActionStep copy() {
        return new ActionStep(this.id, this.toolName, this.actionType, this.parameters, this.createdAt);
    }
}