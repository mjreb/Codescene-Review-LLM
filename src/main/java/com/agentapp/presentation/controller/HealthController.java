package com.agentapp.presentation.controller;

import com.agentapp.application.port.LLMProviderPort;
import com.agentapp.application.port.ToolRegistryPort;
import com.agentapp.application.port.ConversationRepository;
import com.agentapp.presentation.dto.DetailedHealthResponse;
import com.agentapp.presentation.dto.DetailedHealthResponse.ComponentHealthStatus;
import com.agentapp.presentation.dto.HealthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST Controller for health check endpoints.
 * Implements health monitoring according to OpenAPI specification.
 */
@RestController
@RequestMapping("/health")
@Tag(name = "Health", description = "Health check and monitoring endpoints")
public class HealthController {
    
    private static final Logger logger = LoggerFactory.getLogger(HealthController.class);
    
    private final LLMProviderPort llmProvider;
    private final ToolRegistryPort toolRegistry;
    private final ConversationRepository conversationRepository;
    
    public HealthController(LLMProviderPort llmProvider,
                           ToolRegistryPort toolRegistry,
                           ConversationRepository conversationRepository) {
        this.llmProvider = llmProvider;
        this.toolRegistry = toolRegistry;
        this.conversationRepository = conversationRepository;
    }
    
    /**
     * Basic health check.
     */
    @GetMapping
    @Operation(summary = "Health check", description = "Check system health status")
    public ResponseEntity<HealthResponse> getHealth() {
        logger.debug("Health check requested");
        
        String overallStatus = determineOverallHealth();
        HealthResponse response = new HealthResponse(overallStatus);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Detailed health check with component information.
     */
    @GetMapping("/detailed")
    @Operation(summary = "Detailed health check", description = "Get detailed system health status with component information")
    public ResponseEntity<DetailedHealthResponse> getDetailedHealth() {
        logger.debug("Detailed health check requested");
        
        Map<String, ComponentHealthStatus> components = new HashMap<>();
        
        // Check LLM Provider
        ComponentHealthStatus llmStatus = checkLLMProviderHealth();
        components.put("llmProvider", llmStatus);
        
        // Check Tool Registry
        ComponentHealthStatus toolStatus = checkToolRegistryHealth();
        components.put("toolRegistry", toolStatus);
        
        // Check Conversation Repository
        ComponentHealthStatus repoStatus = checkConversationRepositoryHealth();
        components.put("conversationRepository", repoStatus);
        
        // Determine overall status
        String overallStatus = determineOverallHealthFromComponents(components);
        
        DetailedHealthResponse response = new DetailedHealthResponse(overallStatus, components);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Readiness probe for Kubernetes.
     */
    @GetMapping("/readiness")
    @Operation(summary = "Readiness check", description = "Check if system is ready to accept requests")
    public ResponseEntity<Map<String, Object>> getReadiness() {
        logger.debug("Readiness check requested");
        
        boolean ready = isSystemReady();
        
        Map<String, Object> response = new HashMap<>();
        response.put("ready", ready);
        response.put("timestamp", LocalDateTime.now());
        
        HttpStatus status = ready ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).body(response);
    }
    
    /**
     * Liveness probe for Kubernetes.
     */
    @GetMapping("/liveness")
    @Operation(summary = "Liveness check", description = "Check if system is alive")
    public ResponseEntity<Map<String, Object>> getLiveness() {
        logger.debug("Liveness check requested");
        
        Map<String, Object> response = new HashMap<>();
        response.put("alive", true);
        response.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Checks LLM provider health.
     */
    private ComponentHealthStatus checkLLMProviderHealth() {
        ComponentHealthStatus status = new ComponentHealthStatus();
        
        try {
            boolean available = llmProvider.isAvailable();
            LLMProviderPort.HealthStatus healthStatus = llmProvider.getHealthStatus();
            
            status.setStatus(healthStatus == LLMProviderPort.HealthStatus.HEALTHY ? "UP" : "DOWN");
            status.addDetail("available", available);
            status.addDetail("providerName", llmProvider.getProviderName());
            status.addDetail("modelName", llmProvider.getModelName());
            status.setLastChecked(LocalDateTime.now());
            
        } catch (Exception e) {
            logger.error("Error checking LLM provider health", e);
            status.setStatus("DOWN");
            status.addDetail("error", e.getMessage());
        }
        
        return status;
    }
    
    /**
     * Checks tool registry health.
     */
    private ComponentHealthStatus checkToolRegistryHealth() {
        ComponentHealthStatus status = new ComponentHealthStatus();
        
        try {
            int toolCount = toolRegistry.getToolCount();
            
            status.setStatus(toolCount > 0 ? "UP" : "DEGRADED");
            status.addDetail("toolCount", toolCount);
            status.addDetail("registeredTools", toolRegistry.getAllTools().stream()
                .map(com.agentapp.domain.entity.Tool::getName)
                .collect(Collectors.toList()));
            status.setLastChecked(LocalDateTime.now());
            
        } catch (Exception e) {
            logger.error("Error checking tool registry health", e);
            status.setStatus("DOWN");
            status.addDetail("error", e.getMessage());
        }
        
        return status;
    }
    
    /**
     * Checks conversation repository health.
     */
    private ComponentHealthStatus checkConversationRepositoryHealth() {
        ComponentHealthStatus status = new ComponentHealthStatus();
        
        try {
            long count = conversationRepository.count();
            
            status.setStatus("UP");
            status.addDetail("conversationCount", count);
            status.setLastChecked(LocalDateTime.now());
            
        } catch (Exception e) {
            logger.error("Error checking conversation repository health", e);
            status.setStatus("DOWN");
            status.addDetail("error", e.getMessage());
        }
        
        return status;
    }
    
    /**
     * Determines overall health status.
     */
    private String determineOverallHealth() {
        try {
            boolean llmHealthy = llmProvider.isAvailable();
            int toolCount = toolRegistry.getToolCount();
            
            if (llmHealthy && toolCount > 0) {
                return "UP";
            } else if (llmHealthy || toolCount > 0) {
                return "DEGRADED";
            } else {
                return "DOWN";
            }
        } catch (Exception e) {
            logger.error("Error determining overall health", e);
            return "DOWN";
        }
    }
    
    /**
     * Determines overall health from component statuses.
     */
    private String determineOverallHealthFromComponents(Map<String, ComponentHealthStatus> components) {
        long downCount = components.values().stream()
            .filter(c -> "DOWN".equals(c.getStatus()))
            .count();
        
        long degradedCount = components.values().stream()
            .filter(c -> "DEGRADED".equals(c.getStatus()))
            .count();
        
        if (downCount > 0) {
            return "DOWN";
        } else if (degradedCount > 0) {
            return "DEGRADED";
        } else {
            return "UP";
        }
    }
    
    /**
     * Checks if system is ready to accept requests.
     */
    private boolean isSystemReady() {
        try {
            return llmProvider.isAvailable() && toolRegistry.getToolCount() > 0;
        } catch (Exception e) {
            logger.error("Error checking system readiness", e);
            return false;
        }
    }
}

