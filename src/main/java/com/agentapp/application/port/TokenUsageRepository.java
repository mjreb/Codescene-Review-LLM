package com.agentapp.application.port;

import com.agentapp.domain.entity.TokenUsage;

import java.util.List;
import java.util.Optional;

/**
 * Port interface for token usage repository operations.
 * Defines the contract for storing and retrieving token usage data.
 */
public interface TokenUsageRepository {
    
    /**
     * Saves a token usage record.
     * 
     * @param tokenUsage The token usage to save
     */
    void save(TokenUsage tokenUsage);
    
    /**
     * Finds a token usage record by ID.
     * 
     * @param id The token usage ID
     * @return Optional containing the token usage if found
     */
    Optional<TokenUsage> findById(String id);
    
    /**
     * Finds all token usage records for an operation.
     * 
     * @param operationId The operation ID
     * @return List of token usage records
     */
    List<TokenUsage> findByOperationId(String operationId);
    
    /**
     * Finds all token usage records for a conversation.
     * 
     * @param conversationId The conversation ID
     * @return List of token usage records
     */
    List<TokenUsage> findByConversationId(String conversationId);
    
    /**
     * Finds token usage records by operation type.
     * 
     * @param operationType The operation type
     * @return List of token usage records
     */
    List<TokenUsage> findByOperationType(String operationType);
    
    /**
     * Gets all token usage records.
     * 
     * @return List of all token usage records
     */
    List<TokenUsage> findAll();
    
    /**
     * Deletes a token usage record by ID.
     * 
     * @param id The token usage ID
     */
    void deleteById(String id);
    
    /**
     * Deletes all token usage records for an operation.
     * 
     * @param operationId The operation ID
     */
    void deleteByOperationId(String operationId);
    
    /**
     * Deletes all token usage records for a conversation.
     * 
     * @param conversationId The conversation ID
     */
    void deleteByConversationId(String conversationId);
    
    /**
     * Deletes all token usage records.
     */
    void deleteAll();
    
    /**
     * Gets the total count of token usage records.
     * 
     * @return Total count
     */
    long count();
    
    /**
     * Gets the count of token usage records for an operation.
     * 
     * @param operationId The operation ID
     * @return Count of records
     */
    long countByOperationId(String operationId);
    
    /**
     * Gets the count of token usage records for a conversation.
     * 
     * @param conversationId The conversation ID
     * @return Count of records
     */
    long countByConversationId(String conversationId);
}

