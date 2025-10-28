package com.agentapp.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ActionResult represents the outcome of executing a single action step.
 * It contains information about the success, output, and any errors.
 */
public class ActionResult {
    private String id;
    private String actionStepId; // Link to the ActionStep that was executed
    private String toolName;
    private boolean success;
    private String output;
    private String errorMessage;
    private long executionTimeMs;
    private int tokenCount;
    private LocalDateTime createdAt;

    // Constructors
    public ActionResult() {}

    public ActionResult(String id, String actionStepId, String toolName, boolean success, String output, 
                       String errorMessage, long executionTimeMs, int tokenCount, LocalDateTime createdAt) {
        this.id = id;
        this.actionStepId = actionStepId;
        this.toolName = toolName;
        this.success = success;
        this.output = output;
        this.errorMessage = errorMessage;
        this.executionTimeMs = executionTimeMs;
        this.tokenCount = tokenCount;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getActionStepId() { return actionStepId; }
    public void setActionStepId(String actionStepId) { this.actionStepId = actionStepId; }

    public String getToolName() { return toolName; }
    public void setToolName(String toolName) { this.toolName = toolName; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getOutput() { return output; }
    public void setOutput(String output) { this.output = output; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(long executionTimeMs) { this.executionTimeMs = executionTimeMs; }

    public int getTokenCount() { return tokenCount; }
    public void setTokenCount(int tokenCount) { this.tokenCount = tokenCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /**
     * Creates a successful action result.
     */
    public static ActionResult success(String actionStepId, String toolName, String output) {
        ActionResult result = new ActionResult();
        result.setId(UUID.randomUUID().toString());
        result.setActionStepId(actionStepId);
        result.setToolName(toolName);
        result.setSuccess(true);
        result.setOutput(output);
        result.setCreatedAt(LocalDateTime.now());
        return result;
    }

    /**
     * Creates a failed action result.
     */
    public static ActionResult failure(String actionStepId, String toolName, String errorMessage) {
        ActionResult result = new ActionResult();
        result.setId(UUID.randomUUID().toString());
        result.setActionStepId(actionStepId);
        result.setToolName(toolName);
        result.setSuccess(false);
        result.setErrorMessage(errorMessage);
        result.setCreatedAt(LocalDateTime.now());
        return result;
    }

    /**
     * Creates a copy of the ActionResult.
     */
    public ActionResult copy() {
        return new ActionResult(this.id, this.actionStepId, this.toolName, this.success, this.output, 
                               this.errorMessage, this.executionTimeMs, this.tokenCount, this.createdAt);
    }
}