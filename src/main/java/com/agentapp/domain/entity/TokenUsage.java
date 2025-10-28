package com.agentapp.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * TokenUsage domain entity representing token consumption for operations.
 * Tracks input tokens, output tokens, and total usage with associated metadata.
 */
public class TokenUsage {
    private String id;
    private String operationId;
    private String operationType; // "reasoning", "acting", "tool_execution", "llm_call"
    private String conversationId;
    private int inputTokens;
    private int outputTokens;
    private int totalTokens;
    private String modelName;
    private double cost; // Estimated cost in dollars
    private LocalDateTime timestamp;
    private String toolName; // Optional, for tool-specific tracking
    private String metadata; // Additional context as JSON string

    // Constructors
    public TokenUsage() {
        this.id = UUID.randomUUID().toString();
        this.timestamp = LocalDateTime.now();
    }

    public TokenUsage(String id, String operationId, String operationType, String conversationId, 
                     int inputTokens, int outputTokens, int totalTokens, String modelName, 
                     double cost, LocalDateTime timestamp, String toolName, String metadata) {
        this.id = id;
        this.operationId = operationId;
        this.operationType = operationType;
        this.conversationId = conversationId;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.totalTokens = totalTokens;
        this.modelName = modelName;
        this.cost = cost;
        this.timestamp = timestamp;
        this.toolName = toolName;
        this.metadata = metadata;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOperationId() { return operationId; }
    public void setOperationId(String operationId) { this.operationId = operationId; }

    public String getOperationType() { return operationType; }
    public void setOperationType(String operationType) { this.operationType = operationType; }

    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }

    public int getInputTokens() { return inputTokens; }
    public void setInputTokens(int inputTokens) { this.inputTokens = inputTokens; }

    public int getOutputTokens() { return outputTokens; }
    public void setOutputTokens(int outputTokens) { this.outputTokens = outputTokens; }

    public int getTotalTokens() { return totalTokens; }
    public void setTotalTokens(int totalTokens) { this.totalTokens = totalTokens; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getToolName() { return toolName; }
    public void setToolName(String toolName) { this.toolName = toolName; }

    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }

    /**
     * Creates a new TokenUsage instance for an operation.
     */
    public static TokenUsage create(String operationId, String operationType, String conversationId) {
        TokenUsage usage = new TokenUsage();
        usage.setOperationId(operationId);
        usage.setOperationType(operationType);
        usage.setConversationId(conversationId);
        return usage;
    }

    /**
     * Adds tokens to the usage.
     */
    public void addTokens(int inputTokens, int outputTokens) {
        this.inputTokens += inputTokens;
        this.outputTokens += outputTokens;
        this.totalTokens = this.inputTokens + this.outputTokens;
    }

    /**
     * Records token usage with model information.
     */
    public void recordUsage(int inputTokens, int outputTokens, String modelName) {
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.totalTokens = inputTokens + outputTokens;
        this.modelName = modelName;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Calculates estimated cost based on token usage and model pricing.
     * Note: This is a simplified cost calculation. In production, use actual pricing tables.
     */
    public void calculateCost(double costPerInputToken, double costPerOutputToken) {
        this.cost = (inputTokens * costPerInputToken) + (outputTokens * costPerOutputToken);
    }

    /**
     * Creates a copy of the TokenUsage.
     */
    public TokenUsage copy() {
        return new TokenUsage(this.id, this.operationId, this.operationType, this.conversationId,
                             this.inputTokens, this.outputTokens, this.totalTokens, this.modelName,
                             this.cost, this.timestamp, this.toolName, this.metadata);
    }

    @Override
    public String toString() {
        return "TokenUsage{" +
                "id='" + id + '\'' +
                ", operationId='" + operationId + '\'' +
                ", operationType='" + operationType + '\'' +
                ", conversationId='" + conversationId + '\'' +
                ", totalTokens=" + totalTokens +
                ", inputTokens=" + inputTokens +
                ", outputTokens=" + outputTokens +
                ", modelName='" + modelName + '\'' +
                ", cost=" + cost +
                ", timestamp=" + timestamp +
                '}';
    }
}

