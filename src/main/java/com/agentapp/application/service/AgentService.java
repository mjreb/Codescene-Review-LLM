package com.agentapp.application.service;

import com.agentapp.application.port.ConversationRepository;
import com.agentapp.domain.entity.Agent;
import com.agentapp.domain.entity.Conversation;
import com.agentapp.domain.entity.Message;
import com.agentapp.domain.service.ReActOrchestrator;
import com.agentapp.domain.valueobject.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Agent Service for conversation orchestration and ReAct integration.
 * Coordinates between conversations, messages, and the ReAct engine.
 */
@Service
public class AgentService {
    
    private static final Logger logger = LoggerFactory.getLogger(AgentService.class);
    
    private final ConversationRepository conversationRepository;
    private final ReActOrchestrator reactOrchestrator;
    private final TokenTrackingService tokenTrackingService;
    
    public AgentService(ConversationRepository conversationRepository,
                       ReActOrchestrator reactOrchestrator,
                       TokenTrackingService tokenTrackingService) {
        this.conversationRepository = conversationRepository;
        this.reactOrchestrator = reactOrchestrator;
        this.tokenTrackingService = tokenTrackingService;
    }
    
    /**
     * Starts a new conversation with an initial message.
     */
    public Conversation startConversation(String userId, String initialMessage) {
        logger.info("Starting new conversation for user: {}", userId);
        
        // Create agent
        Agent agent = new Agent("ReActAgent", "Intelligent agent using ReAct pattern");
        
        // Create conversation
        Conversation conversation = new Conversation(userId, agent);
        
        // Add user message
        Message userMessage = new Message(conversation.getId(), initialMessage, MessageType.USER);
        conversation.addMessage(userMessage);
        
        // Save conversation
        conversationRepository.save(conversation);
        
        // Process the message asynchronously (for now, synchronously)
        try {
            String agentResponse = processMessage(conversation.getId(), initialMessage);
            
            // Add agent response
            Message agentMessage = new Message(conversation.getId(), agentResponse, MessageType.AGENT);
            conversation.addMessage(agentMessage);
            
            // Save updated conversation
            conversationRepository.save(conversation);
            
        } catch (Exception e) {
            logger.error("Error processing initial message", e);
            Message errorMessage = new Message(conversation.getId(), 
                "I apologize, but I encountered an error processing your message: " + e.getMessage(), 
                MessageType.SYSTEM);
            conversation.addMessage(errorMessage);
            conversation.updateStatus(ConversationStatus.FAILED);
            conversationRepository.save(conversation);
        }
        
        return conversation;
    }
    
    /**
     * Sends a message to an existing conversation.
     */
    public Conversation sendMessage(UUID conversationId, String messageContent) {
        logger.info("Sending message to conversation: {}", conversationId);
        
        // Find conversation
        Conversation conversation = conversationRepository.findById(conversationId)
            .orElseThrow(() -> new IllegalArgumentException("Conversation not found: " + conversationId));
        
        // Check conversation status
        if (conversation.getStatus() == ConversationStatus.COMPLETED) {
            throw new IllegalStateException("Cannot send message to completed conversation");
        }
        
        // Add user message
        Message userMessage = new Message(conversationId, messageContent, MessageType.USER);
        conversation.addMessage(userMessage);
        conversationRepository.save(conversation);
        
        // Process the message
        try {
            String agentResponse = processMessage(conversationId, messageContent);
            
            // Add agent response
            Message agentMessage = new Message(conversationId, agentResponse, MessageType.AGENT);
            conversation.addMessage(agentMessage);
            
            // Update conversation
            conversationRepository.save(conversation);
            
        } catch (Exception e) {
            logger.error("Error processing message", e);
            Message errorMessage = new Message(conversationId, 
                "I apologize, but I encountered an error: " + e.getMessage(), 
                MessageType.SYSTEM);
            conversation.addMessage(errorMessage);
            conversationRepository.save(conversation);
        }
        
        return conversation;
    }
    
    /**
     * Gets a conversation by ID.
     */
    public Conversation getConversation(UUID conversationId) {
        return conversationRepository.findById(conversationId)
            .orElseThrow(() -> new IllegalArgumentException("Conversation not found: " + conversationId));
    }
    
    /**
     * Gets all conversations.
     */
    public List<Conversation> getAllConversations() {
        return conversationRepository.findAll();
    }
    
    /**
     * Gets conversations by user ID.
     */
    public List<Conversation> getConversationsByUser(String userId) {
        return conversationRepository.findByUserId(userId);
    }
    
    /**
     * Deletes a conversation.
     */
    public void deleteConversation(UUID conversationId) {
        logger.info("Deleting conversation: {}", conversationId);
        conversationRepository.deleteById(conversationId);
    }
    
    /**
     * Processes a message through the ReAct engine.
     */
    private String processMessage(UUID conversationId, String message) {
        logger.debug("Processing message through ReAct engine: {}", message);
        
        // Start token tracking
        String operationId = UUID.randomUUID().toString();
        tokenTrackingService.startTokenTracking(operationId, "conversation", conversationId.toString());
        
        try {
            // Create ReAct context
            ReActContext context = ReActContext.create(conversationId, message);
            context.setMaxIterations(5); // Limit iterations for conversations
            
            // Execute ReAct cycle
            ReActResult result = reactOrchestrator.executeReActCycle(context);
            
            // Record token usage (simplified for MVP)
            // In production, this would track actual LLM token usage
            int estimatedTokens = message.length() / 4; // Rough estimate
            tokenTrackingService.recordTokenUsage(
                tokenTrackingService.startTokenTracking(operationId, "reasoning", conversationId.toString()),
                estimatedTokens,
                estimatedTokens / 2
            );
            
            // Return result
            if (result.isSuccess() && result.getResult() != null) {
                return result.getResult();
            } else if (result.getErrorMessage() != null) {
                return "I encountered an issue: " + result.getErrorMessage();
            } else {
                return "I processed your request but didn't generate a specific response.";
            }
            
        } catch (Exception e) {
            logger.error("Error in ReAct processing", e);
            return "I apologize, but I encountered an error while processing your request.";
        }
    }
    
    /**
     * Updates conversation status.
     */
    public Conversation updateConversationStatus(UUID conversationId, ConversationStatus status) {
        Conversation conversation = getConversation(conversationId);
        conversation.updateStatus(status);
        return conversationRepository.save(conversation);
    }
    
    /**
     * Gets conversation statistics.
     */
    public ConversationStats getConversationStats(UUID conversationId) {
        Conversation conversation = getConversation(conversationId);
        
        int messageCount = conversation.getMessageCount();
        int userMessages = (int) conversation.getMessages().stream()
            .filter(Message::isUserMessage)
            .count();
        int agentMessages = (int) conversation.getMessages().stream()
            .filter(Message::isAgentMessage)
            .count();
        
        TokenUsageSummary tokenSummary = tokenTrackingService.getConversationTokenUsageSummary(conversationId.toString());
        
        return new ConversationStats(messageCount, userMessages, agentMessages, 
                                    tokenSummary.getTotalTokens(), tokenSummary.getTotalCost());
    }
    
    /**
     * Simple conversation statistics class.
     */
    public static class ConversationStats {
        private final int totalMessages;
        private final int userMessages;
        private final int agentMessages;
        private final int totalTokens;
        private final double totalCost;
        
        public ConversationStats(int totalMessages, int userMessages, int agentMessages, 
                                int totalTokens, double totalCost) {
            this.totalMessages = totalMessages;
            this.userMessages = userMessages;
            this.agentMessages = agentMessages;
            this.totalTokens = totalTokens;
            this.totalCost = totalCost;
        }
        
        public int getTotalMessages() { return totalMessages; }
        public int getUserMessages() { return userMessages; }
        public int getAgentMessages() { return agentMessages; }
        public int getTotalTokens() { return totalTokens; }
        public double getTotalCost() { return totalCost; }
    }
}

