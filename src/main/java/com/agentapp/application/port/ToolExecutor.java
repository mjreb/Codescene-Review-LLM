package com.agentapp.application.port;

import com.agentapp.domain.entity.Tool;
import com.agentapp.domain.valueobject.ToolResult;
import com.agentapp.domain.valueobject.ReActContext;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Port interface for tool execution.
 * This defines the contract for tool execution implementations.
 */
public interface ToolExecutor {
    
    /**
     * Executes a tool with the given parameters.
     * 
     * @param tool The tool to execute
     * @param parameters The parameters for the tool
     * @param context The ReAct context
     * @return Tool execution result
     */
    ToolResult executeTool(Tool tool, Map<String, Object> parameters, ReActContext context);
    
    /**
     * Executes a tool asynchronously.
     * 
     * @param tool The tool to execute
     * @param parameters The parameters for the tool
     * @param context The ReAct context
     * @return CompletableFuture containing the tool result
     */
    CompletableFuture<ToolResult> executeToolAsync(Tool tool, Map<String, Object> parameters, ReActContext context);
    
    /**
     * Validates tool parameters before execution.
     * 
     * @param tool The tool to validate
     * @param parameters The parameters to validate
     * @return true if valid, false otherwise
     */
    boolean validateParameters(Tool tool, Map<String, Object> parameters);
    
    /**
     * Gets the execution timeout for a tool.
     * 
     * @param tool The tool
     * @return Timeout in milliseconds
     */
    long getExecutionTimeout(Tool tool);
    
    /**
     * Checks if a tool is available for execution.
     * 
     * @param tool The tool to check
     * @return true if available, false otherwise
     */
    boolean isToolAvailable(Tool tool);
    
    /**
     * Gets the health status of a tool.
     * 
     * @param tool The tool to check
     * @return Health status
     */
    ToolHealthStatus getToolHealthStatus(Tool tool);
    
    /**
     * Tool health status enumeration.
     */
    enum ToolHealthStatus {
        HEALTHY,
        DEGRADED,
        UNHEALTHY,
        UNKNOWN
    }
}
