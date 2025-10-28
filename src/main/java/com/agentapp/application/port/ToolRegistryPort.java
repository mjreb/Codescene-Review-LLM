package com.agentapp.application.port;

import com.agentapp.domain.entity.Tool;
import com.agentapp.domain.entity.ToolMetadata;

import java.util.List;
import java.util.Optional;

/**
 * Port interface for tool registry operations.
 * This defines the contract for tool registry implementations.
 */
public interface ToolRegistryPort {
    
    /**
     * Registers a tool in the registry.
     * 
     * @param tool The tool to register
     */
    void registerTool(Tool tool);
    
    /**
     * Unregisters a tool from the registry.
     * 
     * @param toolId The ID of the tool to unregister
     */
    void unregisterTool(String toolId);
    
    /**
     * Gets a tool by ID.
     * 
     * @param toolId The tool ID
     * @return Optional containing the tool if found
     */
    Optional<Tool> getTool(String toolId);
    
    /**
     * Gets all registered tools.
     * 
     * @return List of all registered tools
     */
    List<Tool> getAllTools();
    
    /**
     * Gets tools by capability.
     * 
     * @param capability The capability to search for
     * @return List of tools with the specified capability
     */
    List<Tool> getToolsByCapability(String capability);
    
    /**
     * Gets tools by action type.
     * 
     * @param actionType The action type to search for
     * @return List of tools for the specified action type
     */
    List<Tool> getToolsByActionType(String actionType);
    
    /**
     * Checks if a tool is registered.
     * 
     * @param toolId The tool ID
     * @return true if registered, false otherwise
     */
    boolean isToolRegistered(String toolId);
    
    /**
     * Gets tool metadata by ID.
     * 
     * @param toolId The tool ID
     * @return Optional containing the tool metadata if found
     */
    Optional<ToolMetadata> getToolMetadata(String toolId);
    
    /**
     * Gets all tool metadata.
     * 
     * @return List of all tool metadata
     */
    List<ToolMetadata> getAllToolMetadata();
    
    /**
     * Updates tool metadata.
     * 
     * @param toolId The tool ID
     * @param metadata The updated metadata
     */
    void updateToolMetadata(String toolId, ToolMetadata metadata);
    
    /**
     * Gets the total number of registered tools.
     * 
     * @return Number of registered tools
     */
    int getToolCount();
    
    /**
     * Clears all registered tools.
     */
    void clearAllTools();
}
