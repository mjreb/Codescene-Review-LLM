package com.agentapp.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

/**
 * Request DTO for sending a message to a conversation.
 */
public class SendMessageRequest {
    
    @NotBlank(message = "Message cannot be blank")
    @Size(min = 1, max = 10000, message = "Message must be between 1 and 10000 characters")
    private String message;
    
    private Map<String, Object> context;
    
    // Constructors
    public SendMessageRequest() {}
    
    public SendMessageRequest(String message, Map<String, Object> context) {
        this.message = message;
        this.context = context;
    }
    
    // Getters and Setters
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public Map<String, Object> getContext() {
        return context;
    }
    
    public void setContext(Map<String, Object> context) {
        this.context = context;
    }
}

