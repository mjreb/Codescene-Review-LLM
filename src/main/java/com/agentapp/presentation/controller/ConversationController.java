package com.agentapp.presentation.controller;

import com.agentapp.application.service.AgentService;
import com.agentapp.domain.entity.Conversation;
import com.agentapp.domain.entity.Message;
import com.agentapp.presentation.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST Controller for conversation operations.
 * Implements all conversation-related endpoints from the OpenAPI specification.
 */
@RestController
@RequestMapping("/conversations")
@Tag(name = "Conversations", description = "Conversation management endpoints")
public class ConversationController {
    
    private static final Logger logger = LoggerFactory.getLogger(ConversationController.class);
    
    private final AgentService agentService;
    
    public ConversationController(AgentService agentService) {
        this.agentService = agentService;
    }
    
    /**
     * Starts a new conversation.
     */
    @PostMapping
    @Operation(summary = "Start a new conversation", description = "Creates a new conversation with the agent")
    public ResponseEntity<ConversationResponse> startConversation(
            @Valid @RequestBody StartConversationRequest request) {
        
        logger.info("Starting new conversation");
        
        // Use a default user ID for MVP (in production, extract from authentication)
        String userId = "default-user";
        
        Conversation conversation = agentService.startConversation(userId, request.getInitialMessage());
        
        ConversationResponse response = mapToConversationResponse(conversation);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Gets all conversations.
     */
    @GetMapping
    @Operation(summary = "List conversations", description = "Retrieve all conversations")
    public ResponseEntity<List<ConversationResponse>> listConversations() {
        
        logger.info("Listing all conversations");
        
        List<Conversation> conversations = agentService.getAllConversations();
        List<ConversationResponse> responses = conversations.stream()
            .map(this::mapToConversationResponse)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(responses);
    }
    
    /**
     * Gets a specific conversation.
     */
    @GetMapping("/{conversationId}")
    @Operation(summary = "Get conversation", description = "Retrieve a specific conversation")
    public ResponseEntity<ConversationResponse> getConversation(
            @Parameter(description = "Conversation ID") @PathVariable UUID conversationId) {
        
        logger.info("Getting conversation: {}", conversationId);
        
        Conversation conversation = agentService.getConversation(conversationId);
        ConversationResponse response = mapToConversationResponse(conversation);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Deletes a conversation.
     */
    @DeleteMapping("/{conversationId}")
    @Operation(summary = "Delete conversation", description = "Delete a specific conversation")
    public ResponseEntity<Void> deleteConversation(
            @Parameter(description = "Conversation ID") @PathVariable UUID conversationId) {
        
        logger.info("Deleting conversation: {}", conversationId);
        
        agentService.deleteConversation(conversationId);
        
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Sends a message to a conversation.
     */
    @PostMapping("/{conversationId}/messages")
    @Operation(summary = "Send message", description = "Send a message to a conversation")
    public ResponseEntity<MessageResponse> sendMessage(
            @Parameter(description = "Conversation ID") @PathVariable UUID conversationId,
            @Valid @RequestBody SendMessageRequest request) {
        
        logger.info("Sending message to conversation: {}", conversationId);
        
        Conversation conversation = agentService.sendMessage(conversationId, request.getMessage());
        
        // Get the last message (agent's response)
        Message lastMessage = conversation.getLastMessage();
        MessageResponse response = mapToMessageResponse(lastMessage);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Gets all messages from a conversation.
     */
    @GetMapping("/{conversationId}/messages")
    @Operation(summary = "Get messages", description = "Retrieve all messages from a conversation")
    public ResponseEntity<List<MessageResponse>> getMessages(
            @Parameter(description = "Conversation ID") @PathVariable UUID conversationId) {
        
        logger.info("Getting messages for conversation: {}", conversationId);
        
        Conversation conversation = agentService.getConversation(conversationId);
        
        List<MessageResponse> responses = conversation.getMessages().stream()
            .map(this::mapToMessageResponse)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(responses);
    }
    
    /**
     * Maps a Conversation entity to ConversationResponse DTO.
     */
    private ConversationResponse mapToConversationResponse(Conversation conversation) {
        List<MessageResponse> messageResponses = conversation.getMessages().stream()
            .map(this::mapToMessageResponse)
            .collect(Collectors.toList());
        
        return new ConversationResponse(
            conversation.getId(),
            conversation.getStatus().name(),
            conversation.getCreatedAt(),
            conversation.getUpdatedAt(),
            messageResponses
        );
    }
    
    /**
     * Maps a Message entity to MessageResponse DTO.
     */
    private MessageResponse mapToMessageResponse(Message message) {
        return new MessageResponse(
            message.getId(),
            message.getConversationId(),
            message.getContent(),
            message.getType().name(),
            message.getTimestamp()
        );
    }
}

