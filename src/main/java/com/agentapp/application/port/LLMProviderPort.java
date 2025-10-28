package com.agentapp.application.port;

import com.agentapp.domain.valueobject.LLMRequest;
import com.agentapp.domain.valueobject.LLMResponse;

import java.util.concurrent.CompletableFuture;

/**
 * Port interface for LLM Provider integration.
 * This defines the contract for LLM provider implementations.
 */
public interface LLMProviderPort {
    
    /**
     * Generates a response from the LLM provider.
     * 
     * @param request The LLM request containing prompt and context
     * @return LLM response with generated content
     */
    LLMResponse generateResponse(LLMRequest request);
    
    /**
     * Generates a response asynchronously.
     * 
     * @param request The LLM request containing prompt and context
     * @return CompletableFuture containing the LLM response
     */
    CompletableFuture<LLMResponse> generateResponseAsync(LLMRequest request);
    
    /**
     * Counts tokens in the given text.
     * 
     * @param text The text to count tokens for
     * @return Number of tokens
     */
    int countTokens(String text);
    
    /**
     * Checks if the LLM provider is available.
     * 
     * @return true if available, false otherwise
     */
    boolean isAvailable();
    
    /**
     * Gets the health status of the LLM provider.
     * 
     * @return Health status
     */
    HealthStatus getHealthStatus();
    
    /**
     * Gets the provider name.
     * 
     * @return Provider name
     */
    String getProviderName();
    
    /**
     * Gets the model name being used.
     * 
     * @return Model name
     */
    String getModelName();
    
    /**
     * Health status enumeration.
     */
    enum HealthStatus {
        HEALTHY,
        DEGRADED,
        UNHEALTHY,
        UNKNOWN
    }
}
