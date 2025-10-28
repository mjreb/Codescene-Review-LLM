package com.agentapp.presentation.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for message data.
 */
public class MessageResponse {
    
    private UUID messageId;
    private UUID conversationId;
    private String content;
    private String type;
    private LocalDateTime timestamp;
    
    // Constructors
    public MessageResponse() {}
    
    public MessageResponse(UUID messageId, UUID conversationId, String content, 
                          String type, LocalDateTime timestamp) {
        this.messageId = messageId;
        this.conversationId = conversationId;
        this.content = content;
        this.type = type;
        this.timestamp = timestamp;
    }
    
    // Getters and Setters
    public UUID getMessageId() {
        return messageId;
    }
    
    public void setMessageId(UUID messageId) {
        this.messageId = messageId;
    }
    
    public UUID getConversationId() {
        return conversationId;
    }
    
    public void setConversationId(UUID conversationId) {
        this.conversationId = conversationId;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}

