package com.agentapp.infrastructure.adapter;

import com.agentapp.application.port.ToolRegistryPort;
import com.agentapp.domain.entity.Tool;
import com.agentapp.domain.entity.ToolMetadata;
import com.agentapp.domain.entity.ToolMetadata.ToolHealthStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Tool Registry implementation with capability matching and health monitoring.
 * Manages tools in memory with full metadata support.
 */
@Component
public class ToolRegistryImpl implements ToolRegistryPort {
    
    private static final Logger logger = LoggerFactory.getLogger(ToolRegistryImpl.class);
    
    private final Map<String, Tool> tools = new ConcurrentHashMap<>();
    private final Map<String, ToolMetadata> metadata = new ConcurrentHashMap<>();
    
    @Override
    public void registerTool(Tool tool) {
        if (tool == null) {
            throw new IllegalArgumentException("Tool cannot be null");
        }
        
        if (tool.getName() == null || tool.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tool name cannot be null or empty");
        }
        
        String toolName = tool.getName();
        
        if (tools.containsKey(toolName)) {
            logger.warn("Tool already registered, updating: {}", toolName);
        }
        
        // Register the tool
        tools.put(toolName, tool);
        
        // Create enhanced metadata
        ToolMetadata toolMetadata = createEnhancedMetadata(tool);
        metadata.put(toolName, toolMetadata);
        
        logger.info("Tool registered: {} (version: {})", toolName, tool.getVersion());
    }
    
    @Override
    public void unregisterTool(String toolId) {
        if (toolId == null || toolId.trim().isEmpty()) {
            throw new IllegalArgumentException("Tool ID cannot be null or empty");
        }
        
        tools.remove(toolId);
        metadata.remove(toolId);
        
        logger.info("Tool unregistered: {}", toolId);
    }
    
    @Override
    public Optional<Tool> getTool(String toolId) {
        if (toolId == null || toolId.trim().isEmpty()) {
            return Optional.empty();
        }
        
        return Optional.ofNullable(tools.get(toolId));
    }
    
    @Override
    public List<Tool> getAllTools() {
        return new ArrayList<>(tools.values());
    }
    
    @Override
    public List<Tool> getToolsByCapability(String capability) {
        if (capability == null || capability.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        return tools.values().stream()
            .filter(tool -> {
                String[] capabilities = tool.getCapabilities();
                if (capabilities == null || capabilities.length == 0) {
                    return false;
                }
                return Arrays.stream(capabilities)
                    .anyMatch(cap -> cap.equalsIgnoreCase(capability));
            })
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Tool> getToolsByActionType(String actionType) {
        if (actionType == null || actionType.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        // For now, match against capabilities
        // In the future, this could have more sophisticated matching
        return getToolsByCapability(actionType);
    }
    
    @Override
    public boolean isToolRegistered(String toolId) {
        return toolId != null && tools.containsKey(toolId);
    }
    
    @Override
    public Optional<ToolMetadata> getToolMetadata(String toolId) {
        if (toolId == null || toolId.trim().isEmpty()) {
            return Optional.empty();
        }
        
        return Optional.ofNullable(metadata.get(toolId));
    }
    
    @Override
    public List<ToolMetadata> getAllToolMetadata() {
        return new ArrayList<>(metadata.values());
    }
    
    @Override
    public void updateToolMetadata(String toolId, ToolMetadata newMetadata) {
        if (toolId == null || toolId.trim().isEmpty()) {
            throw new IllegalArgumentException("Tool ID cannot be null or empty");
        }
        
        if (!tools.containsKey(toolId)) {
            throw new IllegalStateException("Tool not registered: " + toolId);
        }
        
        metadata.put(toolId, newMetadata);
        logger.debug("Tool metadata updated: {}", toolId);
    }
    
    @Override
    public int getToolCount() {
        return tools.size();
    }
    
    @Override
    public void clearAllTools() {
        tools.clear();
        metadata.clear();
        logger.info("All tools cleared from registry");
    }
    
    /**
     * Gets all healthy tools (enabled and healthy status).
     */
    public List<Tool> getHealthyTools() {
        return tools.entrySet().stream()
            .filter(entry -> {
                Tool tool = entry.getValue();
                ToolMetadata meta = metadata.get(entry.getKey());
                return tool.isAvailable() && (meta == null || meta.isHealthy());
            })
            .map(Map.Entry::getValue)
            .collect(Collectors.toList());
    }
    
    /**
     * Updates the health status of a tool.
     */
    public void updateToolHealth(String toolName, ToolHealthStatus status) {
        ToolMetadata meta = metadata.get(toolName);
        if (meta != null) {
            meta.updateHealthStatus(status);
            logger.debug("Tool health updated: {} -> {}", toolName, status);
        }
    }
    
    /**
     * Gets the count of healthy tools.
     */
    public int getHealthyToolCount() {
        return getHealthyTools().size();
    }
    
    /**
     * Creates enhanced metadata for a tool.
     */
    private ToolMetadata createEnhancedMetadata(Tool tool) {
        List<String> capabilities = tool.getCapabilities() != null 
            ? Arrays.asList(tool.getCapabilities())
            : new ArrayList<>();
        
        ToolMetadata toolMetadata = ToolMetadata.create(
            tool.getName(),
            tool.getDescription(),
            capabilities
        );
        
        toolMetadata.setVersion(tool.getVersion());
        toolMetadata.setAuthor("Agent Application");
        toolMetadata.setHealthStatus(ToolHealthStatus.HEALTHY);
        toolMetadata.setEnabled(tool.isEnabled());
        
        // Add capability information to properties
        toolMetadata.addProperty("capability_count", capabilities.size());
        toolMetadata.addProperty("tool_id", tool.getId().toString());
        
        return toolMetadata;
    }
}