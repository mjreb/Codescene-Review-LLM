package com.agentapp.infrastructure.adapter;

import com.agentapp.application.port.ToolExecutor;
import com.agentapp.domain.entity.Tool;
import com.agentapp.domain.valueobject.ToolResult;
import com.agentapp.domain.valueobject.ReActContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Tool Executor implementation with validation, error handling, and retry logic.
 * Manages tool execution with comprehensive monitoring and fault tolerance.
 */
@Component
public class ToolExecutorImpl implements ToolExecutor {
    
    private static final Logger logger = LoggerFactory.getLogger(ToolExecutorImpl.class);
    
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final long DEFAULT_TIMEOUT_MS = 30000; // 30 seconds
    private static final long RETRY_DELAY_MS = 1000; // 1 second
    
    @Override
    public ToolResult executeTool(Tool tool, Map<String, Object> parameters, ReActContext context) {
        if (tool == null) {
            return ToolResult.failure("unknown", "error", "Tool cannot be null");
        }
        
        String toolName = tool.getName();
        logger.debug("Executing tool: {}", toolName);
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Validate tool availability
            if (!isToolAvailable(tool)) {
                return ToolResult.failure(toolName, "error", "Tool is not available");
            }
            
            // Validate parameters
            if (!validateParameters(tool, parameters)) {
                return ToolResult.failure(toolName, "error", "Invalid parameters for tool");
            }
            
            // Execute tool with retry logic
            ToolResult result = executeWithRetry(tool, parameters);
            
            // Set execution time
            long executionTime = System.currentTimeMillis() - startTime;
            result.setExecutionTimeMs(executionTime);
            
            logger.debug("Tool execution completed: {} in {}ms", toolName, executionTime);
            
            return result;
            
        } catch (TimeoutException e) {
            logger.error("Tool execution timeout: {}", toolName, e);
            return createErrorResult(toolName, "Execution timeout: " + e.getMessage(), startTime);
        } catch (Exception e) {
            logger.error("Tool execution failed: {}", toolName, e);
            return createErrorResult(toolName, "Execution failed: " + e.getMessage(), startTime);
        }
    }
    
    @Override
    public CompletableFuture<ToolResult> executeToolAsync(Tool tool, Map<String, Object> parameters, ReActContext context) {
        return CompletableFuture.supplyAsync(() -> executeTool(tool, parameters, context))
            .orTimeout(getExecutionTimeout(tool), TimeUnit.MILLISECONDS)
            .exceptionally(throwable -> {
                logger.error("Async tool execution failed: {}", tool.getName(), throwable);
                return createErrorResult(tool.getName(), "Async execution failed: " + throwable.getMessage(), System.currentTimeMillis());
            });
    }
    
    @Override
    public boolean validateParameters(Tool tool, Map<String, Object> parameters) {
        if (tool == null || parameters == null) {
            return false;
        }
        
        try {
            // Delegate to tool's own validation
            return tool.validateParameters(parameters);
        } catch (Exception e) {
            logger.error("Parameter validation failed for tool: {}", tool.getName(), e);
            return false;
        }
    }
    
    @Override
    public long getExecutionTimeout(Tool tool) {
        // Could be configurable per tool in the future
        return DEFAULT_TIMEOUT_MS;
    }
    
    @Override
    public boolean isToolAvailable(Tool tool) {
        if (tool == null) {
            return false;
        }
        
        try {
            return tool.isAvailable();
        } catch (Exception e) {
            logger.error("Error checking tool availability: {}", tool.getName(), e);
            return false;
        }
    }
    
    @Override
    public ToolHealthStatus getToolHealthStatus(Tool tool) {
        if (tool == null) {
            return ToolHealthStatus.UNHEALTHY;
        }
        
        if (!tool.isEnabled()) {
            return ToolHealthStatus.UNHEALTHY;
        }
        
        if (!tool.isAvailable()) {
            return ToolHealthStatus.DEGRADED;
        }
        
        return ToolHealthStatus.HEALTHY;
    }
    
    /**
     * Executes tool with retry logic for transient failures.
     */
    private ToolResult executeWithRetry(Tool tool, Map<String, Object> parameters) throws Exception {
        int attempt = 0;
        Exception lastException = null;
        
        while (attempt < MAX_RETRY_ATTEMPTS) {
            try {
                attempt++;
                logger.debug("Tool execution attempt {} of {} for: {}", attempt, MAX_RETRY_ATTEMPTS, tool.getName());
                
                // Execute the tool
                ToolResult result = tool.execute(parameters);
                
                if (result.isSuccess()) {
                    if (attempt > 1) {
                        logger.info("Tool execution succeeded on retry {} for: {}", attempt, tool.getName());
                    }
                    return result;
                } else {
                    // Tool execution returned failure - no retry needed
                    return result;
                }
                
            } catch (Exception e) {
                lastException = e;
                logger.warn("Tool execution attempt {} failed for {}: {}", attempt, tool.getName(), e.getMessage());
                
                if (attempt < MAX_RETRY_ATTEMPTS) {
                    // Wait before retry with exponential backoff
                    long delay = RETRY_DELAY_MS * attempt;
                    logger.debug("Waiting {}ms before retry", delay);
                    Thread.sleep(delay);
                } else {
                    logger.error("Tool execution failed after {} attempts for: {}", MAX_RETRY_ATTEMPTS, tool.getName());
                }
            }
        }
        
        // All retries exhausted
        throw lastException != null ? lastException : new Exception("Tool execution failed after retries");
    }
    
    /**
     * Creates an error result with execution time.
     */
    private ToolResult createErrorResult(String toolName, String errorMessage, long startTime) {
        ToolResult result = ToolResult.failure(toolName, errorMessage);
        result.setId(UUID.randomUUID().toString());
        result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
        result.setTimestamp(LocalDateTime.now());
        return result;
    }
}