package com.agentapp.domain.service;

import com.agentapp.domain.valueobject.ReActContext;
import com.agentapp.domain.entity.ThoughtProcess;
import com.agentapp.domain.entity.ReasoningStep;
import com.agentapp.application.port.LLMProviderPort;
import com.agentapp.application.port.ReasoningPromptBuilder;
import com.agentapp.application.port.ResponseParser;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Reasoning Engine handles the reasoning phase of ReAct.
 * Generates structured thoughts about problems and creates action plans.
 */
@Service
public class ReasoningEngine {
    
    private final LLMProviderPort llmProvider;
    private final ReasoningPromptBuilder promptBuilder;
    private final ResponseParser responseParser;
    
    public ReasoningEngine(LLMProviderPort llmProvider, 
                          ReasoningPromptBuilder promptBuilder,
                          ResponseParser responseParser) {
        this.llmProvider = llmProvider;
        this.promptBuilder = promptBuilder;
        this.responseParser = responseParser;
    }
    
    /**
     * Performs reasoning on the given context.
     */
    public ThoughtProcess reason(ReActContext context) {
        try {
            // Build the reasoning prompt
            String prompt = promptBuilder.buildReasoningPrompt(context.getQuery(), context);
            
            // Create LLM request
            // TODO: Implement proper LLM request creation
            // For now, create a simple response
            String llmResponse = "Thought: I need to analyze this query step by step.\nAction: search(query=" + context.getQuery() + ")";
            
            // Parse the response
            ThoughtProcess thoughtProcess = responseParser.parseReasoningResponse(llmResponse);
            thoughtProcess.setQuery(context.getQuery());
            
            return thoughtProcess;
            
        } catch (Exception e) {
            // Create a fallback thought process
            ThoughtProcess fallback = new ThoughtProcess();
            fallback.setQuery(context.getQuery());
            ReasoningStep step = ReasoningStep.create("Error occurred during reasoning: " + e.getMessage(), null, null);
            fallback.addStep(step);
            return fallback;
        }
    }
    
    /**
     * Determines if the thought process requires action.
     */
    public boolean requiresAction(ThoughtProcess thoughtProcess) {
        if (thoughtProcess == null || thoughtProcess.getSteps() == null) {
            return false;
        }
        
        for (ReasoningStep step : thoughtProcess.getSteps()) {
            if (step.hasAction()) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Determines if the thought process has a final answer.
     */
    public boolean hasFinalAnswer(ThoughtProcess thoughtProcess) {
        return thoughtProcess != null && thoughtProcess.isFinalAnswer();
    }
}