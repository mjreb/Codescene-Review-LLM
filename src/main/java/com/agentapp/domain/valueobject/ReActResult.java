package com.agentapp.domain.valueobject;


import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

/**
 * ReActResult represents the result of a complete ReAct cycle.
 * This is a value object that encapsulates the outcome of reasoning and acting.
 */
public class ReActResult {
    
    private String id;
    private boolean completed;
    private boolean success;
    private String result;
    private String errorMessage;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long executionTimeMs;
    private int iterationCount;
    private ReActContext context;
    private List<ReActState> stateHistory;
    private List<String> errorHistory;
    private String completionReason;
    private Exception error;
    private Map<String, Object> metadata;
    
    // Constructors
    public ReActResult() {
        this.stateHistory = new ArrayList<>();
        this.errorHistory = new ArrayList<>();
        this.metadata = new HashMap<>();
    }
    
    public ReActResult(String id, boolean completed, boolean success, String result, String errorMessage,
                       LocalDateTime startTime, LocalDateTime endTime, long executionTimeMs,
                       int iterationCount, ReActContext context, List<ReActState> stateHistory,
                       List<String> errorHistory, String completionReason, Exception error,
                       Map<String, Object> metadata) {
        this.id = id;
        this.completed = completed;
        this.success = success;
        this.result = result;
        this.errorMessage = errorMessage;
        this.startTime = startTime;
        this.endTime = endTime;
        this.executionTimeMs = executionTimeMs;
        this.iterationCount = iterationCount;
        this.context = context;
        this.stateHistory = stateHistory != null ? new ArrayList<>(stateHistory) : new ArrayList<>();
        this.errorHistory = errorHistory != null ? new ArrayList<>(errorHistory) : new ArrayList<>();
        this.completionReason = completionReason;
        this.error = error;
        this.metadata = metadata != null ? new HashMap<>(metadata) : new HashMap<>();
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(long executionTimeMs) { this.executionTimeMs = executionTimeMs; }
    public int getIterationCount() { return iterationCount; }
    public void setIterationCount(int iterationCount) { this.iterationCount = iterationCount; }
    public ReActContext getContext() { return context; }
    public void setContext(ReActContext context) { this.context = context; }
    public List<ReActState> getStateHistory() { return stateHistory; }
    public void setStateHistory(List<ReActState> stateHistory) { this.stateHistory = stateHistory; }
    public List<String> getErrorHistory() { return errorHistory; }
    public void setErrorHistory(List<String> errorHistory) { this.errorHistory = errorHistory; }
    public String getCompletionReason() { return completionReason; }
    public void setCompletionReason(String completionReason) { this.completionReason = completionReason; }
    public Exception getError() { return error; }
    public void setError(Exception error) { this.error = error; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    
    /**
     * Creates a successful ReAct result.
     */
    public static ReActResult success(String result, ReActContext context) {
        ReActResult reactResult = new ReActResult();
        reactResult.setCompleted(true);
        reactResult.setSuccess(true);
        reactResult.setResult(result);
        reactResult.setContext(context);
        reactResult.setEndTime(LocalDateTime.now());
        reactResult.setStateHistory(new ArrayList<>());
        reactResult.setErrorHistory(new ArrayList<>());
        reactResult.setMetadata(new HashMap<>());
        return reactResult;
    }
    
    /**
     * Creates a failed ReAct result.
     */
    public static ReActResult failure(String errorMessage, ReActContext context) {
        ReActResult reactResult = new ReActResult();
        reactResult.setCompleted(true);
        reactResult.setSuccess(false);
        reactResult.setErrorMessage(errorMessage);
        reactResult.setContext(context);
        reactResult.setEndTime(LocalDateTime.now());
        reactResult.setStateHistory(new ArrayList<>());
        reactResult.setErrorHistory(new ArrayList<>());
        reactResult.setMetadata(new HashMap<>());
        return reactResult;
    }
    
    /**
     * Adds a state to the state history.
     */
    public void addState(ReActState state) {
        if (stateHistory == null) {
            stateHistory = new ArrayList<>();
        }
        stateHistory.add(state);
    }
    
    /**
     * Adds an error to the error history.
     */
    public void addError(String error) {
        if (errorHistory == null) {
            errorHistory = new ArrayList<>();
        }
        errorHistory.add(error);
    }
    
    /**
     * Adds metadata to the result.
     */
    public void addMetadata(String key, Object value) {
        if (metadata == null) {
            metadata = new HashMap<>();
        }
        metadata.put(key, value);
    }
    
    /**
     * Gets metadata value by key.
     */
    public Object getMetadata(String key) {
        return metadata != null ? metadata.get(key) : null;
    }
    
    /**
     * Checks if the ReAct cycle failed.
     */
    public boolean isFailure() {
        return !success;
    }
    
    /**
     * Gets a summary of the ReAct result.
     */
    public String getSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("ReAct Result: ");
        summary.append(success ? "SUCCESS" : "FAILURE");
        summary.append(" (").append(iterationCount).append(" iterations)");
        summary.append(" in ").append(getExecutionTimeMs()).append("ms");
        
        if (completionReason != null && !completionReason.isEmpty()) {
            summary.append(" - ").append(completionReason);
        }
        
        if (result != null && !result.isEmpty()) {
            summary.append(" - ").append(result);
        }
        
        if (errorMessage != null && !errorMessage.isEmpty()) {
            summary.append(" - Error: ").append(errorMessage);
        }
        
        return summary.toString();
    }
    
    /**
     * Validates the ReAct result.
     */
    public boolean isValid() {
        if (startTime == null) {
            return false;
        }
        
        if (completed && endTime == null) {
            return false;
        }
        
        if (success && (result == null || result.trim().isEmpty())) {
            return false;
        }
        
        if (!success && (errorMessage == null || errorMessage.trim().isEmpty())) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Creates a copy of the ReAct result.
     */
    public ReActResult copy() {
        List<ReActState> copiedStateHistory = new ArrayList<>();
        if (stateHistory != null) {
            copiedStateHistory.addAll(stateHistory);
        }
        
        List<String> copiedErrorHistory = new ArrayList<>();
        if (errorHistory != null) {
            copiedErrorHistory.addAll(errorHistory);
        }
        
        Map<String, Object> copiedMetadata = new HashMap<>();
        if (metadata != null) {
            copiedMetadata.putAll(metadata);
        }
        
        ReActResult copy = new ReActResult();
        copy.setId(this.id);
        copy.setCompleted(this.completed);
        copy.setSuccess(this.success);
        copy.setResult(this.result);
        copy.setErrorMessage(this.errorMessage);
        copy.setStartTime(this.startTime);
        copy.setEndTime(this.endTime);
        copy.setExecutionTimeMs(this.executionTimeMs);
        copy.setIterationCount(this.iterationCount);
        copy.setContext(this.context);
        copy.setStateHistory(copiedStateHistory);
        copy.setErrorHistory(copiedErrorHistory);
        copy.setCompletionReason(this.completionReason);
        copy.setError(this.error);
        copy.setMetadata(copiedMetadata);
        return copy;
    }
}
