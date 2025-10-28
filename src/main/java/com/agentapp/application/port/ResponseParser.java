package com.agentapp.application.port;

import com.agentapp.domain.entity.ThoughtProcess;

/**
 * Interface for parsing LLM responses into domain objects.
 */
public interface ResponseParser {
    
    /**
     * Parses a reasoning response from the LLM into a ThoughtProcess.
     *
     * @param response The raw response from the LLM.
     * @return A parsed ThoughtProcess object.
     */
    ThoughtProcess parseReasoningResponse(String response);
}