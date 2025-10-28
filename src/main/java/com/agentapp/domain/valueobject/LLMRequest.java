package com.agentapp.domain.valueobject;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

/**
 * LLMRequest represents a request to an LLM provider.
 */
public class LLMRequest {
    private String id;
    private String prompt;
    private String model;
    private double temperature;
    private int maxTokens;
    private Map<String, Object> parameters;
    private LocalDateTime timestamp;

    // Constructors
    public LLMRequest() {
        this.parameters = new HashMap<>();
    }

    public LLMRequest(String id, String prompt, String model, double temperature, int maxTokens, 
                      Map<String, Object> parameters, LocalDateTime timestamp) {
        this.id = id;
        this.prompt = prompt;
        this.model = model;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
        this.parameters = parameters != null ? new HashMap<>(parameters) : new HashMap<>();
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public int getMaxTokens() { return maxTokens; }
    public void setMaxTokens(int maxTokens) { this.maxTokens = maxTokens; }

    public Map<String, Object> getParameters() { return parameters; }
    public void setParameters(Map<String, Object> parameters) { this.parameters = parameters; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    /**
     * Creates a new LLMRequest.
     */
    public static LLMRequest create(String prompt, String model) {
        LLMRequest request = new LLMRequest();
        request.setId(UUID.randomUUID().toString());
        request.setPrompt(prompt);
        request.setModel(model);
        request.setTemperature(0.7);
        request.setMaxTokens(1000);
        request.setTimestamp(LocalDateTime.now());
        return request;
    }

    /**
     * Creates a copy of the LLMRequest.
     */
    public LLMRequest copy() {
        return new LLMRequest(this.id, this.prompt, this.model, this.temperature, this.maxTokens, 
                             this.parameters, this.timestamp);
    }
}