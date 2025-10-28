package com.agentapp.domain.valueobject;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

/**
 * LLMResponse represents a response from an LLM provider.
 */
public class LLMResponse {
    private String id;
    private String content;
    private String model;
    private int tokenCount;
    private long processingTimeMs;
    private boolean success;
    private String errorMessage;
    private Map<String, Object> metadata;
    private LocalDateTime timestamp;

    // Constructors
    public LLMResponse() {
        this.metadata = new HashMap<>();
    }

    public LLMResponse(String id, String content, String model, int tokenCount, long processingTimeMs, 
                       boolean success, String errorMessage, Map<String, Object> metadata, LocalDateTime timestamp) {
        this.id = id;
        this.content = content;
        this.model = model;
        this.tokenCount = tokenCount;
        this.processingTimeMs = processingTimeMs;
        this.success = success;
        this.errorMessage = errorMessage;
        this.metadata = metadata != null ? new HashMap<>(metadata) : new HashMap<>();
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getTokenCount() { return tokenCount; }
    public void setTokenCount(int tokenCount) { this.tokenCount = tokenCount; }

    public long getProcessingTimeMs() { return processingTimeMs; }
    public void setProcessingTimeMs(long processingTimeMs) { this.processingTimeMs = processingTimeMs; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    /**
     * Creates a successful LLMResponse.
     */
    public static LLMResponse success(String content, String model, int tokenCount) {
        LLMResponse response = new LLMResponse();
        response.setId(UUID.randomUUID().toString());
        response.setContent(content);
        response.setModel(model);
        response.setTokenCount(tokenCount);
        response.setSuccess(true);
        response.setTimestamp(LocalDateTime.now());
        return response;
    }

    /**
     * Creates a failed LLMResponse.
     */
    public static LLMResponse failure(String errorMessage, String model) {
        LLMResponse response = new LLMResponse();
        response.setId(UUID.randomUUID().toString());
        response.setModel(model);
        response.setSuccess(false);
        response.setErrorMessage(errorMessage);
        response.setTimestamp(LocalDateTime.now());
        return response;
    }

    /**
     * Creates a copy of the LLMResponse.
     */
    public LLMResponse copy() {
        return new LLMResponse(this.id, this.content, this.model, this.tokenCount, this.processingTimeMs, 
                              this.success, this.errorMessage, this.metadata, this.timestamp);
    }
}