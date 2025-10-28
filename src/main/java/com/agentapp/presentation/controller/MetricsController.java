package com.agentapp.presentation.controller;

import com.agentapp.application.port.ConversationRepository;
import com.agentapp.application.service.TokenTrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for metrics endpoints.
 * Provides performance, usage, and token metrics.
 */
@RestController
@RequestMapping("/metrics")
@Tag(name = "Metrics", description = "Performance and usage metrics endpoints")
public class MetricsController {
    
    private static final Logger logger = LoggerFactory.getLogger(MetricsController.class);
    
    private final ConversationRepository conversationRepository;
    private final TokenTrackingService tokenTrackingService;
    
    public MetricsController(ConversationRepository conversationRepository,
                            TokenTrackingService tokenTrackingService) {
        this.conversationRepository = conversationRepository;
        this.tokenTrackingService = tokenTrackingService;
    }
    
    /**
     * Gets performance metrics.
     */
    @GetMapping("/performance")
    @Operation(summary = "Performance metrics", description = "Retrieve system performance metrics")
    public ResponseEntity<Map<String, Object>> getPerformanceMetrics() {
        logger.debug("Performance metrics requested");
        
        Map<String, Object> metrics = new HashMap<>();
        
        // Placeholder metrics for MVP
        metrics.put("averageResponseTime", 0.0);
        metrics.put("totalRequests", 0);
        metrics.put("successfulRequests", 0);
        metrics.put("failedRequests", 0);
        metrics.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(metrics);
    }
    
    /**
     * Gets usage metrics.
     */
    @GetMapping("/usage")
    @Operation(summary = "Usage metrics", description = "Retrieve system usage metrics")
    public ResponseEntity<Map<String, Object>> getUsageMetrics() {
        logger.debug("Usage metrics requested");
        
        Map<String, Object> metrics = new HashMap<>();
        
        try {
            long totalConversations = conversationRepository.count();
            long activeConversations = conversationRepository.findByStatus("ACTIVE").size();
            
            metrics.put("activeConversations", activeConversations);
            metrics.put("totalConversations", totalConversations);
            metrics.put("messagesPerMinute", 0.0); // Placeholder
            metrics.put("timestamp", LocalDateTime.now());
            
        } catch (Exception e) {
            logger.error("Error collecting usage metrics", e);
            metrics.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(metrics);
    }
    
    /**
     * Gets token usage metrics.
     */
    @GetMapping("/tokens")
    @Operation(summary = "Token usage metrics", description = "Retrieve token usage metrics")
    public ResponseEntity<Map<String, Object>> getTokenMetrics() {
        logger.debug("Token usage metrics requested");
        
        Map<String, Object> metrics = new HashMap<>();
        
        try {
            // Placeholder for MVP - in production, aggregate from all conversations
            metrics.put("totalTokens", 0);
            metrics.put("tokensPerRequest", 0.0);
            metrics.put("estimatedCost", 0.0);
            metrics.put("timestamp", LocalDateTime.now());
            
        } catch (Exception e) {
            logger.error("Error collecting token metrics", e);
            metrics.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(metrics);
    }
}

