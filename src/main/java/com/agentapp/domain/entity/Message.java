package com.agentapp.domain.entity;

import com.agentapp.domain.valueobject.MessageType;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Domain entity representing a message within a conversation.
 * 
 * A message can be from a user, the agent, or the system, and contains
 * the content and metadata for the message.
 */
public class Message {
    
    private final UUID id;
    private final UUID conversationId;
    private final String content;
    private final MessageType type;
    private final LocalDateTime timestamp;
    private final String metadata;
    
    public Message(UUID conversationId, String content, MessageType type) {
        this.id = UUID.randomUUID();
        this.conversationId = conversationId;
        this.content = content;
        this.type = type;
        this.timestamp = LocalDateTime.now();
        this.metadata = null;
    }
    
    public Message(UUID conversationId, String content, MessageType type, String metadata) {
        this.id = UUID.randomUUID();
        this.conversationId = conversationId;
        this.content = content;
        this.type = type;
        this.timestamp = LocalDateTime.now();
        this.metadata = metadata;
    }
    
    /**
     * Checks if this is a user message.
     * 
     * @return true if this is a user message
     */
    public boolean isUserMessage() {
        return type == MessageType.USER;
    }
    
    /**
     * Checks if this is an agent message.
     * 
     * @return true if this is an agent message
     */
    public boolean isAgentMessage() {
        return type == MessageType.AGENT;
    }
    
    /**
     * Checks if this is a system message.
     * 
     * @return true if this is a system message
     */
    public boolean isSystemMessage() {
        return type == MessageType.SYSTEM;
    }
    
    // Getters
    public UUID getId() {
        return id;
    }
    
    public UUID getConversationId() {
        return conversationId;
    }
    
    public String getContent() {
        return content;
    }
    
    public MessageType getType() {
        return type;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public String getMetadata() {
        return metadata;
    }
    
    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", conversationId=" + conversationId +
                ", type=" + type +
                ", timestamp=" + timestamp +
                ", contentLength=" + (content != null ? content.length() : 0) +
                '}';
    }
}
