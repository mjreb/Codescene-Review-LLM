package com.agentapp.domain.entity;

import com.agentapp.domain.valueobject.ConversationStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Domain entity representing a conversation between a user and the agent.
 * 
 * A conversation contains a series of messages and maintains the context
 * for the ReAct pattern execution.
 */
public class Conversation {
    
    private final UUID id;
    private final String userId;
    private final Agent agent;
    private ConversationStatus status;
    private final List<Message> messages;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastMessageAt;
    
    public Conversation(String userId, Agent agent) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.agent = agent;
        this.status = ConversationStatus.ACTIVE;
        this.messages = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.lastMessageAt = LocalDateTime.now();
    }
    
    /**
     * Adds a message to the conversation.
     * 
     * @param message the message to add
     */
    public void addMessage(Message message) {
        this.messages.add(message);
        this.updatedAt = LocalDateTime.now();
        this.lastMessageAt = LocalDateTime.now();
    }
    
    /**
     * Updates the conversation status.
     * 
     * @param status the new status
     */
    public void updateStatus(ConversationStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    
    /**
     * Gets the last message in the conversation.
     * 
     * @return the last message, or null if no messages
     */
    public Message getLastMessage() {
        return messages.isEmpty() ? null : messages.get(messages.size() - 1);
    }
    
    /**
     * Gets the number of messages in the conversation.
     * 
     * @return the message count
     */
    public int getMessageCount() {
        return messages.size();
    }
    
    // Getters
    public UUID getId() {
        return id;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public Agent getAgent() {
        return agent;
    }
    
    public ConversationStatus getStatus() {
        return status;
    }
    
    public List<Message> getMessages() {
        return new ArrayList<>(messages);
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public LocalDateTime getLastMessageAt() {
        return lastMessageAt;
    }
    
    @Override
    public String toString() {
        return "Conversation{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", status=" + status +
                ", messageCount=" + messages.size() +
                ", lastMessageAt=" + lastMessageAt +
                '}';
    }
}
