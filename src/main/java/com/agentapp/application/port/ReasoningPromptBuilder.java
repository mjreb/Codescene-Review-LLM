package com.agentapp.application.port;

import com.agentapp.domain.valueobject.ReActContext;

/**
 * Interface for building reasoning prompts for LLM interactions.
 */
public interface ReasoningPromptBuilder {
    
    /**
     * Builds a reasoning prompt based on the query and context.
     *
     * @param query The user's query or current problem.
     * @param context The current ReAct context.
     * @return A formatted prompt string for the LLM.
     */
    String buildReasoningPrompt(String query, ReActContext context);
}