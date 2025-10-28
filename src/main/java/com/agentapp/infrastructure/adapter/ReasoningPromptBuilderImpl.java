package com.agentapp.infrastructure.adapter;

import com.agentapp.application.port.ReasoningPromptBuilder;
import com.agentapp.domain.valueobject.ReActContext;
import org.springframework.stereotype.Component;

/**
 * Simple implementation of ReasoningPromptBuilder for MVP.
 */
@Component
public class ReasoningPromptBuilderImpl implements ReasoningPromptBuilder {
    
    @Override
    public String buildReasoningPrompt(String query, ReActContext context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are an AI agent that uses the ReAct (Reasoning and Acting) pattern.\n");
        prompt.append("Your task is to reason about the following query and determine what actions to take.\n\n");
        prompt.append("Query: ").append(query).append("\n\n");
        
        if (context.getThoughtProcesses() != null && !context.getThoughtProcesses().isEmpty()) {
            prompt.append("Previous reasoning steps:\n");
            for (int i = 0; i < context.getThoughtProcesses().size(); i++) {
                prompt.append("Step ").append(i + 1).append(": ");
                prompt.append(context.getThoughtProcesses().get(i).getQuery()).append("\n");
            }
            prompt.append("\n");
        }
        
        prompt.append("Please provide your reasoning and any actions you want to take.\n");
        prompt.append("Format your response as:\n");
        prompt.append("Thought: [your reasoning]\n");
        prompt.append("Action: [action to take, if any]\n");
        prompt.append("Observation: [what you observed, if any]\n");
        
        return prompt.toString();
    }
}