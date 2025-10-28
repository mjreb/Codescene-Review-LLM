package com.agentapp.infrastructure.repository;

import com.agentapp.application.port.ConversationRepository;
import com.agentapp.domain.entity.Conversation;
import com.agentapp.domain.valueobject.ConversationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of ConversationRepository.
 * Stores conversations in memory with cleanup of expired conversations.
 */
@Repository
public class InMemoryConversationRepository implements ConversationRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(InMemoryConversationRepository.class);
    
    private final Map<UUID, Conversation> conversations = new ConcurrentHashMap<>();
    private final Map<String, List<UUID>> userIndex = new ConcurrentHashMap<>();
    
    @Override
    public Conversation save(Conversation conversation) {
        if (conversation == null) {
            throw new IllegalArgumentException("Conversation cannot be null");
        }
        
        UUID id = conversation.getId();
        
        conversations.put(id, conversation);
        
        // Update user index
        String userId = conversation.getUserId();
        if (userId != null) {
            userIndex.computeIfAbsent(userId, k -> new ArrayList<>()).add(id);
        }
        
        logger.debug("Conversation saved: {}", id);
        return conversation;
    }
    
    @Override
    public Optional<Conversation> findById(UUID id) {
        return Optional.ofNullable(conversations.get(id));
    }
    
    @Override
    public List<Conversation> findAll() {
        return new ArrayList<>(conversations.values());
    }
    
    @Override
    public List<Conversation> findByUserId(String userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        
        List<UUID> ids = userIndex.getOrDefault(userId, new ArrayList<>());
        return ids.stream()
            .map(conversations::get)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Conversation> findByStatus(String status) {
        if (status == null) {
            return new ArrayList<>();
        }
        
        return conversations.values().stream()
            .filter(c -> status.equals(c.getStatus().name()))
            .collect(Collectors.toList());
    }
    
    @Override
    public void deleteById(UUID id) {
        Conversation conversation = conversations.remove(id);
        if (conversation != null) {
            // Remove from user index
            String userId = conversation.getUserId();
            if (userId != null) {
                List<UUID> userConvs = userIndex.get(userId);
                if (userConvs != null) {
                    userConvs.remove(id);
                }
            }
            logger.debug("Conversation deleted: {}", id);
        }
    }
    
    @Override
    public boolean existsById(UUID id) {
        return conversations.containsKey(id);
    }
    
    @Override
    public long count() {
        return conversations.size();
    }
    
    /**
     * Cleans up expired conversations.
     */
    public void cleanupExpired(int timeoutMinutes) {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(timeoutMinutes);
        
        List<UUID> toRemove = conversations.values().stream()
            .filter(c -> c.getUpdatedAt().isBefore(cutoff))
            .filter(c -> c.getStatus() != ConversationStatus.COMPLETED)
            .map(Conversation::getId)
            .collect(Collectors.toList());
        
        toRemove.forEach(this::deleteById);
        
        if (!toRemove.isEmpty()) {
            logger.info("Cleaned up {} expired conversations", toRemove.size());
        }
    }
}

