package com.agentapp.domain.valueobject;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;

/**
 * TokenUsageSummary value object representing aggregated token usage information.
 * Provides analytics and reporting on token consumption.
 */
public class TokenUsageSummary {
    private final String operationId;
    private final String conversationId;
    private final int totalInputTokens;
    private final int totalOutputTokens;
    private final int totalTokens;
    private final double totalCost;
    private final int operationCount;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final Map<String, Integer> tokensByType;
    private final Map<String, Integer> tokensByModel;

    public TokenUsageSummary(String operationId, String conversationId, int totalInputTokens, 
                            int totalOutputTokens, int totalTokens, double totalCost, 
                            int operationCount, LocalDateTime startTime, LocalDateTime endTime,
                            Map<String, Integer> tokensByType, Map<String, Integer> tokensByModel) {
        this.operationId = operationId;
        this.conversationId = conversationId;
        this.totalInputTokens = totalInputTokens;
        this.totalOutputTokens = totalOutputTokens;
        this.totalTokens = totalTokens;
        this.totalCost = totalCost;
        this.operationCount = operationCount;
        this.startTime = startTime;
        this.endTime = endTime;
        this.tokensByType = tokensByType != null ? new HashMap<>(tokensByType) : new HashMap<>();
        this.tokensByModel = tokensByModel != null ? new HashMap<>(tokensByModel) : new HashMap<>();
    }

    // Getters
    public String getOperationId() { return operationId; }
    public String getConversationId() { return conversationId; }
    public int getTotalInputTokens() { return totalInputTokens; }
    public int getTotalOutputTokens() { return totalOutputTokens; }
    public int getTotalTokens() { return totalTokens; }
    public double getTotalCost() { return totalCost; }
    public int getOperationCount() { return operationCount; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public Map<String, Integer> getTokensByType() { return new HashMap<>(tokensByType); }
    public Map<String, Integer> getTokensByModel() { return new HashMap<>(tokensByModel); }

    /**
     * Gets average tokens per operation.
     */
    public double getAverageTokensPerOperation() {
        return operationCount > 0 ? (double) totalTokens / operationCount : 0;
    }

    /**
     * Gets average cost per operation.
     */
    public double getAverageCostPerOperation() {
        return operationCount > 0 ? totalCost / operationCount : 0;
    }

    /**
     * Gets the duration of the summarized period.
     */
    public long getDurationSeconds() {
        if (startTime == null || endTime == null) {
            return 0;
        }
        return java.time.Duration.between(startTime, endTime).getSeconds();
    }

    /**
     * Creates an empty summary.
     */
    public static TokenUsageSummary empty(String operationId, String conversationId) {
        return new TokenUsageSummary(operationId, conversationId, 0, 0, 0, 0.0, 0,
                                    LocalDateTime.now(), LocalDateTime.now(),
                                    new HashMap<>(), new HashMap<>());
    }

    @Override
    public String toString() {
        return "TokenUsageSummary{" +
                "operationId='" + operationId + '\'' +
                ", conversationId='" + conversationId + '\'' +
                ", totalTokens=" + totalTokens +
                ", totalInputTokens=" + totalInputTokens +
                ", totalOutputTokens=" + totalOutputTokens +
                ", totalCost=" + totalCost +
                ", operationCount=" + operationCount +
                ", averageTokensPerOp=" + getAverageTokensPerOperation() +
                ", averageCostPerOp=" + getAverageCostPerOperation() +
                '}';
    }
}

