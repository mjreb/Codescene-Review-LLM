package com.agentapp.infrastructure.adapter;

import com.agentapp.application.port.ResponseParser;
import com.agentapp.domain.entity.ThoughtProcess;
import com.agentapp.domain.entity.ReasoningStep;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Simple implementation of ResponseParser for MVP.
 */
@Component
public class ResponseParserImpl implements ResponseParser {
    
    private static final Pattern THOUGHT_PATTERN = Pattern.compile("Thought:\\s*(.+?)(?=Action:|Observation:|$)", Pattern.DOTALL);
    private static final Pattern ACTION_PATTERN = Pattern.compile("Action:\\s*(.+?)(?=Observation:|$)", Pattern.DOTALL);
    private static final Pattern OBSERVATION_PATTERN = Pattern.compile("Observation:\\s*(.+?)(?=Thought:|Action:|$)", Pattern.DOTALL);
    
    @Override
    public ThoughtProcess parseReasoningResponse(String response) {
        ThoughtProcess thoughtProcess = ThoughtProcess.create("Parsed from LLM response");
        
        // Extract thoughts, actions, and observations from the response
        List<String> thoughts = extractMatches(response, THOUGHT_PATTERN);
        List<String> actions = extractMatches(response, ACTION_PATTERN);
        List<String> observations = extractMatches(response, OBSERVATION_PATTERN);
        
        // Create reasoning steps
        int maxSteps = Math.max(thoughts.size(), Math.max(actions.size(), observations.size()));
        for (int i = 0; i < maxSteps; i++) {
            String thought = i < thoughts.size() ? thoughts.get(i).trim() : "";
            String action = i < actions.size() ? actions.get(i).trim() : "";
            String observation = i < observations.size() ? observations.get(i).trim() : "";
            
            ReasoningStep step = ReasoningStep.create(thought, action, observation);
            thoughtProcess.addStep(step);
        }
        
        // Check if there's a final answer in the last thought
        if (!thoughts.isEmpty()) {
            String lastThought = thoughts.get(thoughts.size() - 1);
            if (lastThought.toLowerCase().contains("final answer") || 
                lastThought.toLowerCase().contains("i can now provide the answer")) {
                thoughtProcess.setFinalAnswer(lastThought);
            }
        }
        
        return thoughtProcess;
    }
    
    private List<String> extractMatches(String text, Pattern pattern) {
        List<String> matches = new ArrayList<>();
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            matches.add(matcher.group(1).trim());
        }
        return matches;
    }
}