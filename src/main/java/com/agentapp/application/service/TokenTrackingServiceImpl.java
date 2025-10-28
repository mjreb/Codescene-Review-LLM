package com.agentapp.application.service;

import com.agentapp.application.port.TokenUsageRepository;
import com.agentapp.domain.entity.TokenUsage;
import com.agentapp.domain.valueobject.TokenUsageSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of TokenTrackingService for monitoring and analyzing token usage.
 * Provides comprehensive token tracking with analytics and reporting.
 */
@Service
public class TokenTrackingServiceImpl implements TokenTrackingService {
    
    private static final Logger logger = LoggerFactory.getLogger(TokenTrackingServiceImpl.class);
    
    // Cost per 1K tokens (simplified pricing - should be configurable per model)
    private static final double DEFAULT_INPUT_COST_PER_1K = 0.0015; // $0.0015 per 1K input tokens
    private static final double DEFAULT_OUTPUT_COST_PER_1K = 0.002; // $0.002 per 1K output tokens
    
    private final TokenUsageRepository tokenUsageRepository;
    
    public TokenTrackingServiceImpl(TokenUsageRepository tokenUsageRepository) {
        this.tokenUsageRepository = tokenUsageRepository;
    }
    
    @Override
    public TokenUsage startTokenTracking(String operationId, String operationType, String conversationId) {
        if (operationId == null || operationId.trim().isEmpty()) {
            throw new IllegalArgumentException("Operation ID cannot be null or empty");
        }
        
        TokenUsage tokenUsage = TokenUsage.create(operationId, operationType, conversationId);
        tokenUsageRepository.save(tokenUsage);
        
        logger.debug("Started token tracking for operation: {} (type: {})", operationId, operationType);
        
        return tokenUsage;
    }
    
    @Override
    public void recordTokenUsage(TokenUsage tokenUsage, int inputTokens, int outputTokens) {
        if (tokenUsage == null) {
            throw new IllegalArgumentException("TokenUsage cannot be null");
        }
        
        tokenUsage.addTokens(inputTokens, outputTokens);
        tokenUsage.calculateCost(DEFAULT_INPUT_COST_PER_1K / 1000, DEFAULT_OUTPUT_COST_PER_1K / 1000);
        tokenUsageRepository.save(tokenUsage);
        
        logger.debug("Recorded token usage: {} tokens (input: {}, output: {})", 
                    tokenUsage.getTotalTokens(), inputTokens, outputTokens);
    }
    
    @Override
    public void recordTokenUsage(TokenUsage tokenUsage, int inputTokens, int outputTokens, String modelName) {
        if (tokenUsage == null) {
            throw new IllegalArgumentException("TokenUsage cannot be null");
        }
        
        tokenUsage.recordUsage(inputTokens, outputTokens, modelName);
        tokenUsage.calculateCost(DEFAULT_INPUT_COST_PER_1K / 1000, DEFAULT_OUTPUT_COST_PER_1K / 1000);
        tokenUsageRepository.save(tokenUsage);
        
        logger.debug("Recorded token usage for model {}: {} tokens (input: {}, output: {})", 
                    modelName, tokenUsage.getTotalTokens(), inputTokens, outputTokens);
    }
    
    @Override
    public void completeTokenTracking(TokenUsage tokenUsage) {
        if (tokenUsage == null) {
            return;
        }
        
        tokenUsage.setTimestamp(LocalDateTime.now());
        tokenUsageRepository.save(tokenUsage);
        
        logger.debug("Completed token tracking for operation: {} (total tokens: {})", 
                    tokenUsage.getOperationId(), tokenUsage.getTotalTokens());
    }
    
    @Override
    public TokenUsageSummary getTokenUsageSummary(String operationId) {
        if (operationId == null || operationId.trim().isEmpty()) {
            return TokenUsageSummary.empty(operationId, null);
        }
        
        List<TokenUsage> usages = tokenUsageRepository.findByOperationId(operationId);
        return calculateSummary(operationId, null, usages);
    }
    
    @Override
    public TokenUsageSummary getConversationTokenUsageSummary(String conversationId) {
        if (conversationId == null || conversationId.trim().isEmpty()) {
            return TokenUsageSummary.empty(null, conversationId);
        }
        
        List<TokenUsage> usages = tokenUsageRepository.findByConversationId(conversationId);
        return calculateSummary(null, conversationId, usages);
    }
    
    @Override
    public List<TokenUsage> getTokenUsageByOperation(String operationId) {
        if (operationId == null || operationId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        return tokenUsageRepository.findByOperationId(operationId);
    }
    
    @Override
    public List<TokenUsage> getTokenUsageByConversation(String conversationId) {
        if (conversationId == null || conversationId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        return tokenUsageRepository.findByConversationId(conversationId);
    }
    
    @Override
    public int getTotalTokensForOperation(String operationId) {
        List<TokenUsage> usages = getTokenUsageByOperation(operationId);
        return usages.stream()
            .mapToInt(TokenUsage::getTotalTokens)
            .sum();
    }
    
    @Override
    public int getTotalTokensForConversation(String conversationId) {
        List<TokenUsage> usages = getTokenUsageByConversation(conversationId);
        return usages.stream()
            .mapToInt(TokenUsage::getTotalTokens)
            .sum();
    }
    
    @Override
    public double getEstimatedCostForOperation(String operationId) {
        List<TokenUsage> usages = getTokenUsageByOperation(operationId);
        return usages.stream()
            .mapToDouble(TokenUsage::getCost)
            .sum();
    }
    
    @Override
    public double getEstimatedCostForConversation(String conversationId) {
        List<TokenUsage> usages = getTokenUsageByConversation(conversationId);
        return usages.stream()
            .mapToDouble(TokenUsage::getCost)
            .sum();
    }
    
    @Override
    public void clearTokenUsageForOperation(String operationId) {
        tokenUsageRepository.deleteByOperationId(operationId);
        logger.info("Cleared token usage for operation: {}", operationId);
    }
    
    @Override
    public void clearTokenUsageForConversation(String conversationId) {
        tokenUsageRepository.deleteByConversationId(conversationId);
        logger.info("Cleared token usage for conversation: {}", conversationId);
    }
    
    /**
     * Calculates a comprehensive usage summary from a list of token usages.
     */
    private TokenUsageSummary calculateSummary(String operationId, String conversationId, List<TokenUsage> usages) {
        if (usages == null || usages.isEmpty()) {
            return TokenUsageSummary.empty(operationId, conversationId);
        }
        
        int totalInputTokens = usages.stream().mapToInt(TokenUsage::getInputTokens).sum();
        int totalOutputTokens = usages.stream().mapToInt(TokenUsage::getOutputTokens).sum();
        int totalTokens = usages.stream().mapToInt(TokenUsage::getTotalTokens).sum();
        double totalCost = usages.stream().mapToDouble(TokenUsage::getCost).sum();
        int operationCount = usages.size();
        
        LocalDateTime startTime = usages.stream()
            .map(TokenUsage::getTimestamp)
            .filter(Objects::nonNull)
            .min(LocalDateTime::compareTo)
            .orElse(LocalDateTime.now());
        
        LocalDateTime endTime = usages.stream()
            .map(TokenUsage::getTimestamp)
            .filter(Objects::nonNull)
            .max(LocalDateTime::compareTo)
            .orElse(LocalDateTime.now());
        
        // Aggregate tokens by type
        Map<String, Integer> tokensByType = usages.stream()
            .filter(u -> u.getOperationType() != null)
            .collect(Collectors.groupingBy(
                TokenUsage::getOperationType,
                Collectors.summingInt(TokenUsage::getTotalTokens)
            ));
        
        // Aggregate tokens by model
        Map<String, Integer> tokensByModel = usages.stream()
            .filter(u -> u.getModelName() != null)
            .collect(Collectors.groupingBy(
                TokenUsage::getModelName,
                Collectors.summingInt(TokenUsage::getTotalTokens)
            ));
        
        return new TokenUsageSummary(
            operationId,
            conversationId,
            totalInputTokens,
            totalOutputTokens,
            totalTokens,
            totalCost,
            operationCount,
            startTime,
            endTime,
            tokensByType,
            tokensByModel
        );
    }
}

