package com.agentapp.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for starting a new conversation.
 */
public class StartConversationRequest {
    
    @NotBlank(message = "Initial message cannot be blank")
    @Size(min = 1, max = 10000, message = "Initial message must be between 1 and 10000 characters")
    private String initialMessage;
    
    private ConversationSettings settings;
    
    // Constructors
    public StartConversationRequest() {}
    
    public StartConversationRequest(String initialMessage, ConversationSettings settings) {
        this.initialMessage = initialMessage;
        this.settings = settings;
    }
    
    // Getters and Setters
    public String getInitialMessage() {
        return initialMessage;
    }
    
    public void setInitialMessage(String initialMessage) {
        this.initialMessage = initialMessage;
    }
    
    public ConversationSettings getSettings() {
        return settings;
    }
    
    public void setSettings(ConversationSettings settings) {
        this.settings = settings;
    }
    
    /**
     * Conversation settings nested class.
     */
    public static class ConversationSettings {
        private Integer maxMessages = 100;
        private Integer timeoutMinutes = 60;
        
        public Integer getMaxMessages() {
            return maxMessages;
        }
        
        public void setMaxMessages(Integer maxMessages) {
            this.maxMessages = maxMessages;
        }
        
        public Integer getTimeoutMinutes() {
            return timeoutMinutes;
        }
        
        public void setTimeoutMinutes(Integer timeoutMinutes) {
            this.timeoutMinutes = timeoutMinutes;
        }
    }
}

