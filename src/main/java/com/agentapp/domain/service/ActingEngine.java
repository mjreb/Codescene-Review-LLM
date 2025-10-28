package com.agentapp.domain.service;

import com.agentapp.domain.entity.ThoughtProcess;
import com.agentapp.domain.entity.ReasoningStep;
import com.agentapp.domain.entity.ActionPlan;
import com.agentapp.domain.entity.ActionStep;
import com.agentapp.domain.entity.ActionResult;
import com.agentapp.domain.entity.Observation;
import com.agentapp.domain.valueobject.ReActContext;
import com.agentapp.application.port.ToolRegistryPort;
import com.agentapp.application.port.ToolSelector;
import com.agentapp.application.port.ToolExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Acting Engine handles the acting phase of ReAct.
 * Plans and executes actions based on reasoning outcomes.
 */
@Service
public class ActingEngine {
    
    private final ToolRegistryPort toolRegistry;
    private final ToolSelector toolSelector;
    private final ToolExecutor toolExecutor;
    
    public ActingEngine(ToolRegistryPort toolRegistry, 
                       ToolSelector toolSelector,
                       ToolExecutor toolExecutor) {
        this.toolRegistry = toolRegistry;
        this.toolSelector = toolSelector;
        this.toolExecutor = toolExecutor;
    }
    
    /**
     * Creates an action plan from a thought process.
     */
    public ActionPlan createActionPlan(ThoughtProcess thoughtProcess, ReActContext context) {
        ActionPlan actionPlan = ActionPlan.create(thoughtProcess.getId());
        
        if (thoughtProcess.getSteps() != null) {
            for (ReasoningStep step : thoughtProcess.getSteps()) {
                if (step.hasAction()) {
                    // Parse action string to create ActionStep
                    ActionStep actionStep = parseActionStep(step.getAction());
                    if (actionStep != null) {
                        actionPlan.addAction(actionStep);
                    }
                }
            }
        }
        
        return actionPlan;
    }
    
    /**
     * Executes an action plan.
     */
    public List<ActionResult> executeActionPlan(ActionPlan actionPlan, ReActContext context) {
        List<ActionResult> results = new ArrayList<>();
        
        if (actionPlan.getActions() != null) {
            for (ActionStep actionStep : actionPlan.getActions()) {
                try {
                    // Execute the action step
                    ActionResult result = executeActionStep(actionStep, context);
                    results.add(result);
                } catch (Exception e) {
                    ActionResult errorResult = ActionResult.failure(actionStep.getId(), actionStep.getToolName(), e.getMessage());
                    results.add(errorResult);
                }
            }
        }
        
        return results;
    }
    
    /**
     * Creates an observation from action results.
     */
    public Observation createObservation(List<ActionResult> actionResults, ReActContext context) {
        StringBuilder observationText = new StringBuilder();
        boolean hasSuccess = false;
        boolean hasFailure = false;
        
        for (ActionResult result : actionResults) {
            if (result.isSuccess()) {
                hasSuccess = true;
                observationText.append("Successfully executed ").append(result.getToolName()).append(": ").append(result.getOutput()).append("\n");
            } else {
                hasFailure = true;
                observationText.append("Failed to execute ").append(result.getToolName()).append(": ").append(result.getErrorMessage()).append("\n");
            }
        }
        
        boolean isFinalResult = hasSuccess && !hasFailure;
        boolean requiresMoreReasoning = hasFailure || actionResults.isEmpty();
        
        return Observation.create(observationText.toString(), isFinalResult, requiresMoreReasoning);
    }
    
    /**
     * Parses an action string to create an ActionStep.
     */
    private ActionStep parseActionStep(String actionString) {
        if (actionString == null || actionString.trim().isEmpty()) {
            return null;
        }
        
        // Simple parsing: tool_name(param=value)
        if (actionString.contains("(") && actionString.contains(")")) {
            int parenIndex = actionString.indexOf("(");
            String toolName = actionString.substring(0, parenIndex).trim();
            String paramsString = actionString.substring(parenIndex + 1, actionString.lastIndexOf(")"));
            
            // Parse parameters
            java.util.Map<String, Object> parameters = new java.util.HashMap<>();
            if (!paramsString.trim().isEmpty()) {
                String[] pairs = paramsString.split(",");
                for (String pair : pairs) {
                    String[] keyValue = pair.split("=", 2);
                    if (keyValue.length == 2) {
                        String key = keyValue[0].trim();
                        String value = keyValue[1].trim();
                        parameters.put(key, value);
                    }
                }
            }
            
            return ActionStep.create(toolName, "GENERAL", parameters);
        }
        
        return null;
    }
    
    /**
     * Executes a single action step.
     */
    private ActionResult executeActionStep(ActionStep actionStep, ReActContext context) {
        try {
            // Get the tool from the registry
            String toolName = actionStep.getToolName();
            com.agentapp.domain.entity.Tool tool = toolRegistry.getTool(toolName).orElse(null);
            
            if (tool == null) {
                return ActionResult.failure(actionStep.getId(), toolName, "Tool not found: " + toolName);
            }
            
            // Execute the tool using the ToolExecutor
            com.agentapp.domain.valueobject.ToolResult toolResult = toolExecutor.executeTool(tool, actionStep.getParameters(), context);
            
            // Convert ToolResult to ActionResult
            if (toolResult.isSuccess()) {
                return ActionResult.success(actionStep.getId(), toolName, toolResult.getResult());
            } else {
                return ActionResult.failure(actionStep.getId(), toolName, toolResult.getErrorMessage());
            }
            
        } catch (Exception e) {
            return ActionResult.failure(actionStep.getId(), actionStep.getToolName(), "Execution error: " + e.getMessage());
        }
    }
}