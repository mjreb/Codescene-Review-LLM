package com.agentapp.application.port;

import com.agentapp.domain.entity.Conversation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Port interface for conversation repository operations.
 */
public interface ConversationRepository {
    
    /**
     * Saves a conversation.
     */
    Conversation save(Conversation conversation);
    
    /**
     * Finds a conversation by ID.
     */
    Optional<Conversation> findById(UUID id);
    
    /**
     * Finds all conversations.
     */
    List<Conversation> findAll();
    
    /**
     * Finds conversations by user ID.
     */
    List<Conversation> findByUserId(String userId);
    
    /**
     * Finds conversations by status.
     */
    List<Conversation> findByStatus(String status);
    
    /**
     * Deletes a conversation by ID.
     */
    void deleteById(UUID id);
    
    /**
     * Checks if a conversation exists.
     */
    boolean existsById(UUID id);
    
    /**
     * Gets the count of conversations.
     */
    long count();
}

