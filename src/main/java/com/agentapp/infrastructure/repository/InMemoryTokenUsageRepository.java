package com.agentapp.infrastructure.repository;

import com.agentapp.application.port.TokenUsageRepository;
import com.agentapp.domain.entity.TokenUsage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of TokenUsageRepository.
 * Stores token usage records in memory for MVP phase.
 */
@Repository
public class InMemoryTokenUsageRepository implements TokenUsageRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(InMemoryTokenUsageRepository.class);
    
    private final Map<String, TokenUsage> tokenUsageStore = new ConcurrentHashMap<>();
    private final Map<String, List<String>> operationIndex = new ConcurrentHashMap<>();
    private final Map<String, List<String>> conversationIndex = new ConcurrentHashMap<>();
    private final Map<String, List<String>> typeIndex = new ConcurrentHashMap<>();
    
    @Override
    public void save(TokenUsage tokenUsage) {
        if (tokenUsage == null) {
            throw new IllegalArgumentException("TokenUsage cannot be null");
        }
        
        if (tokenUsage.getId() == null) {
            throw new IllegalArgumentException("TokenUsage ID cannot be null");
        }
        
        tokenUsageStore.put(tokenUsage.getId(), tokenUsage);
        
        // Update indexes
        updateIndex(operationIndex, tokenUsage.getOperationId(), tokenUsage.getId());
        updateIndex(conversationIndex, tokenUsage.getConversationId(), tokenUsage.getId());
        updateIndex(typeIndex, tokenUsage.getOperationType(), tokenUsage.getId());
        
        logger.debug("Token usage saved: {}", tokenUsage.getId());
    }
    
    @Override
    public Optional<TokenUsage> findById(String id) {
        return Optional.ofNullable(tokenUsageStore.get(id));
    }
    
    @Override
    public List<TokenUsage> findByOperationId(String operationId) {
        if (operationId == null) {
            return new ArrayList<>();
        }
        
        List<String> ids = operationIndex.getOrDefault(operationId, new ArrayList<>());
        return ids.stream()
            .map(tokenUsageStore::get)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<TokenUsage> findByConversationId(String conversationId) {
        if (conversationId == null) {
            return new ArrayList<>();
        }
        
        List<String> ids = conversationIndex.getOrDefault(conversationId, new ArrayList<>());
        return ids.stream()
            .map(tokenUsageStore::get)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<TokenUsage> findByOperationType(String operationType) {
        if (operationType == null) {
            return new ArrayList<>();
        }
        
        List<String> ids = typeIndex.getOrDefault(operationType, new ArrayList<>());
        return ids.stream()
            .map(tokenUsageStore::get)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<TokenUsage> findAll() {
        return new ArrayList<>(tokenUsageStore.values());
    }
    
    @Override
    public void deleteById(String id) {
        TokenUsage tokenUsage = tokenUsageStore.remove(id);
        
        if (tokenUsage != null) {
            // Remove from indexes
            removeFromIndex(operationIndex, tokenUsage.getOperationId(), id);
            removeFromIndex(conversationIndex, tokenUsage.getConversationId(), id);
            removeFromIndex(typeIndex, tokenUsage.getOperationType(), id);
            
            logger.debug("Token usage deleted: {}", id);
        }
    }
    
    @Override
    public void deleteByOperationId(String operationId) {
        if (operationId == null) {
            return;
        }
        
        List<String> ids = operationIndex.getOrDefault(operationId, new ArrayList<>());
        ids.forEach(this::deleteById);
        operationIndex.remove(operationId);
        
        logger.debug("Token usage deleted for operation: {}", operationId);
    }
    
    @Override
    public void deleteByConversationId(String conversationId) {
        if (conversationId == null) {
            return;
        }
        
        List<String> ids = conversationIndex.getOrDefault(conversationId, new ArrayList<>());
        ids.forEach(this::deleteById);
        conversationIndex.remove(conversationId);
        
        logger.debug("Token usage deleted for conversation: {}", conversationId);
    }
    
    @Override
    public void deleteAll() {
        tokenUsageStore.clear();
        operationIndex.clear();
        conversationIndex.clear();
        typeIndex.clear();
        
        logger.info("All token usage records deleted");
    }
    
    @Override
    public long count() {
        return tokenUsageStore.size();
    }
    
    @Override
    public long countByOperationId(String operationId) {
        if (operationId == null) {
            return 0;
        }
        return operationIndex.getOrDefault(operationId, new ArrayList<>()).size();
    }
    
    @Override
    public long countByConversationId(String conversationId) {
        if (conversationId == null) {
            return 0;
        }
        return conversationIndex.getOrDefault(conversationId, new ArrayList<>()).size();
    }
    
    /**
     * Updates an index with a new entry.
     */
    private void updateIndex(Map<String, List<String>> index, String key, String value) {
        if (key == null) {
            return;
        }
        
        index.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
    }
    
    /**
     * Removes an entry from an index.
     */
    private void removeFromIndex(Map<String, List<String>> index, String key, String value) {
        if (key == null) {
            return;
        }
        
        List<String> list = index.get(key);
        if (list != null) {
            list.remove(value);
            if (list.isEmpty()) {
                index.remove(key);
            }
        }
    }
}

