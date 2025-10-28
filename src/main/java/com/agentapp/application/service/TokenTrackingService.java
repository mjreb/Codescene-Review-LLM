package com.agentapp.application.service;

import com.agentapp.domain.entity.TokenUsage;
import com.agentapp.domain.valueobject.TokenUsageSummary;

import java.util.List;

/**
 * Token Tracking Service for monitoring and analyzing token usage.
 * Provides comprehensive token tracking, analytics, and reporting capabilities.
 */
public interface TokenTrackingService {
    
    /**
     * Starts tracking tokens for an operation.
     * 
     * @param operationId Unique identifier for the operation
     * @param operationType Type of operation (reasoning, acting, etc.)
     * @param conversationId Associated conversation ID
     * @return TokenUsage instance for tracking
     */
    TokenUsage startTokenTracking(String operationId, String operationType, String conversationId);
    
    /**
     * Records token usage for an operation.
     * 
     * @param tokenUsage The token usage instance
     * @param inputTokens Number of input tokens used
     * @param outputTokens Number of output tokens used
     */
    void recordTokenUsage(TokenUsage tokenUsage, int inputTokens, int outputTokens);
    
    /**
     * Records token usage with model information.
     * 
     * @param tokenUsage The token usage instance
     * @param inputTokens Number of input tokens used
     * @param outputTokens Number of output tokens used
     * @param modelName Name of the model used
     */
    void recordTokenUsage(TokenUsage tokenUsage, int inputTokens, int outputTokens, String modelName);
    
    /**
     * Completes token tracking for an operation.
     * 
     * @param tokenUsage The token usage instance to complete
     */
    void completeTokenTracking(TokenUsage tokenUsage);
    
    /**
     * Gets token usage summary for an operation.
     * 
     * @param operationId The operation ID
     * @return Token usage summary
     */
    TokenUsageSummary getTokenUsageSummary(String operationId);
    
    /**
     * Gets token usage summary for a conversation.
     * 
     * @param conversationId The conversation ID
     * @return Token usage summary for the conversation
     */
    TokenUsageSummary getConversationTokenUsageSummary(String conversationId);
    
    /**
     * Gets all token usage records for an operation.
     * 
     * @param operationId The operation ID
     * @return List of token usage records
     */
    List<TokenUsage> getTokenUsageByOperation(String operationId);
    
    /**
     * Gets all token usage records for a conversation.
     * 
     * @param conversationId The conversation ID
     * @return List of token usage records
     */
    List<TokenUsage> getTokenUsageByConversation(String conversationId);
    
    /**
     * Gets total tokens used for an operation.
     * 
     * @param operationId The operation ID
     * @return Total tokens used
     */
    int getTotalTokensForOperation(String operationId);
    
    /**
     * Gets total tokens used for a conversation.
     * 
     * @param conversationId The conversation ID
     * @return Total tokens used
     */
    int getTotalTokensForConversation(String conversationId);
    
    /**
     * Gets estimated cost for an operation.
     * 
     * @param operationId The operation ID
     * @return Estimated cost in dollars
     */
    double getEstimatedCostForOperation(String operationId);
    
    /**
     * Gets estimated cost for a conversation.
     * 
     * @param conversationId The conversation ID
     * @return Estimated cost in dollars
     */
    double getEstimatedCostForConversation(String conversationId);
    
    /**
     * Clears all token usage records for an operation.
     * 
     * @param operationId The operation ID
     */
    void clearTokenUsageForOperation(String operationId);
    
    /**
     * Clears all token usage records for a conversation.
     * 
     * @param conversationId The conversation ID
     */
    void clearTokenUsageForConversation(String conversationId);
}

