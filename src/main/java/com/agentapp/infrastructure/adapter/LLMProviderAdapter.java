package com.agentapp.infrastructure.adapter;

import com.agentapp.application.port.LLMProviderPort;
import com.agentapp.domain.valueobject.LLMRequest;
import com.agentapp.domain.valueobject.LLMResponse;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Simple LLM Provider Adapter for testing purposes.
 * This is a placeholder implementation that simulates LLM responses.
 */
@Component
public class LLMProviderAdapter implements LLMProviderPort {
    
    @Override
    public LLMResponse generateResponse(LLMRequest request) {
        // Simple mock response
        LLMResponse response = new LLMResponse();
        response.setId(java.util.UUID.randomUUID().toString());
        response.setContent("Mock LLM response for: " + request.getPrompt());
        response.setModel("mock-model");
        response.setTokenCount(30);
        response.setSuccess(true);
        response.setTimestamp(java.time.LocalDateTime.now());
        return response;
    }
    
    @Override
    public CompletableFuture<LLMResponse> generateResponseAsync(LLMRequest request) {
        return CompletableFuture.supplyAsync(() -> generateResponse(request));
    }
    
    @Override
    public int countTokens(String text) {
        // Simple token counting - roughly 4 characters per token
        return text != null ? text.length() / 4 : 0;
    }
    
    @Override
    public boolean isAvailable() {
        return true;
    }
    
    @Override
    public HealthStatus getHealthStatus() {
        return HealthStatus.HEALTHY;
    }
    
    @Override
    public String getProviderName() {
        return "MockLLMProvider";
    }
    
    @Override
    public String getModelName() {
        return "mock-model";
    }
}