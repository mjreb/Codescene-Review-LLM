package com.agentapp.infrastructure.adapter;

import com.agentapp.application.port.ToolSelector;
import com.agentapp.domain.entity.Tool;
import com.agentapp.domain.entity.ActionStep;
import com.agentapp.domain.valueobject.ReActContext;
import com.agentapp.application.port.ToolRegistryPort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple Tool Selector implementation for testing purposes.
 * This is a placeholder implementation that selects tools based on simple criteria.
 */
@Component
public class ToolSelectorImpl implements ToolSelector {
    
    private final ToolRegistryPort toolRegistry;
    
    public ToolSelectorImpl(ToolRegistryPort toolRegistry) {
        this.toolRegistry = toolRegistry;
    }
    
    @Override
    public List<Tool> selectTools(ActionStep actionStep, ReActContext context) {
        List<Tool> selectedTools = new ArrayList<>();
        
        // Simple tool selection based on tool name
        if (actionStep.getToolName() != null) {
            java.util.Optional<Tool> toolOpt = toolRegistry.getTool(actionStep.getToolName());
            if (toolOpt.isPresent()) {
                selectedTools.add(toolOpt.get());
            }
        }
        
        return selectedTools;
    }
    
}