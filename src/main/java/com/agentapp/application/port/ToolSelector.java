package com.agentapp.application.port;

import com.agentapp.domain.entity.ActionStep;
import com.agentapp.domain.entity.Tool;
import com.agentapp.domain.valueobject.ReActContext;

import java.util.List;

/**
 * Interface for selecting appropriate tools for action execution.
 */
public interface ToolSelector {
    
    /**
     * Selects suitable tools for the given action step.
     *
     * @param actionStep The action step that needs tools.
     * @param context The current ReAct context.
     * @return A list of suitable tools for the action.
     */
    List<Tool> selectTools(ActionStep actionStep, ReActContext context);
}