package com.agentapp.domain.valueobject;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

/**
 * ToolResult represents the result of executing a tool.
 */
public class ToolResult {
    private String id;
    private String toolName;
    private String actionType;
    private boolean success;
    private String result;
    private String errorMessage;
    private long executionTimeMs;
    private int tokenCount;
    private Map<String, Object> metadata;
    private LocalDateTime timestamp;

    // Constructors
    public ToolResult() {
        this.metadata = new HashMap<>();
    }

    public ToolResult(String id, String toolName, String actionType, boolean success, String result, String errorMessage, 
                      long executionTimeMs, int tokenCount, Map<String, Object> metadata, LocalDateTime timestamp) {
        this.id = id;
        this.toolName = toolName;
        this.actionType = actionType;
        this.success = success;
        this.result = result;
        this.errorMessage = errorMessage;
        this.executionTimeMs = executionTimeMs;
        this.tokenCount = tokenCount;
        this.metadata = metadata != null ? new HashMap<>(metadata) : new HashMap<>();
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getToolName() { return toolName; }
    public void setToolName(String toolName) { this.toolName = toolName; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(long executionTimeMs) { this.executionTimeMs = executionTimeMs; }

    public int getTokenCount() { return tokenCount; }
    public void setTokenCount(int tokenCount) { this.tokenCount = tokenCount; }

    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    
    /**
     * Creates a successful tool result.
     */
    public static ToolResult success(String toolName, String actionType, String result) {
        ToolResult toolResult = new ToolResult();
        toolResult.setToolName(toolName);
        toolResult.setActionType(actionType);
        toolResult.setSuccess(true);
        toolResult.setResult(result);
        return toolResult;
    }
    
    /**
     * Creates a failed tool result.
     */
    public static ToolResult failure(String toolName, String actionType, String errorMessage) {
        ToolResult toolResult = new ToolResult();
        toolResult.setToolName(toolName);
        toolResult.setActionType(actionType);
        toolResult.setSuccess(false);
        toolResult.setErrorMessage(errorMessage);
        return toolResult;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    /**
     * Creates a successful ToolResult.
     */
    public static ToolResult success(String toolName, String result) {
        ToolResult toolResult = new ToolResult();
        toolResult.setId(UUID.randomUUID().toString());
        toolResult.setToolName(toolName);
        toolResult.setSuccess(true);
        toolResult.setResult(result);
        toolResult.setTimestamp(LocalDateTime.now());
        return toolResult;
    }

    /**
     * Creates a failed ToolResult.
     */
    public static ToolResult failure(String toolName, String errorMessage) {
        ToolResult toolResult = new ToolResult();
        toolResult.setId(UUID.randomUUID().toString());
        toolResult.setToolName(toolName);
        toolResult.setSuccess(false);
        toolResult.setErrorMessage(errorMessage);
        toolResult.setTimestamp(LocalDateTime.now());
        return toolResult;
    }

    /**
     * Creates a copy of the ToolResult.
     */
    public ToolResult copy() {
        return new ToolResult(this.id, this.toolName, this.actionType, this.success, this.result, this.errorMessage, 
                             this.executionTimeMs, this.tokenCount, this.metadata, this.timestamp);
    }
}