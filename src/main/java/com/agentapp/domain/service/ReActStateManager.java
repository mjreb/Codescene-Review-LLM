package com.agentapp.domain.service;

import com.agentapp.domain.valueobject.ReActContext;
import com.agentapp.domain.valueobject.ReActResult;
import com.agentapp.domain.valueobject.ReActState;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * ReAct State Manager handles state transitions and validation.
 * Manages the state machine for ReAct cycles.
 */
@Service
public class ReActStateManager {
    
    /**
     * Validates if a state transition is allowed.
     */
    public boolean isValidTransition(ReActState from, ReActState to) {
        switch (from) {
            case REASONING:
                return to == ReActState.ACTING || to == ReActState.COMPLETED || to == ReActState.FAILED;
            case ACTING:
                return to == ReActState.OBSERVING || to == ReActState.FAILED;
            case OBSERVING:
                return to == ReActState.REASONING || to == ReActState.COMPLETED || to == ReActState.FAILED;
            case COMPLETED:
            case FAILED:
                return false; // Terminal states
            default:
                return false;
        }
    }
    
    /**
     * Transitions to the next state based on context.
     */
    public ReActState getNextState(ReActState currentState, ReActContext context) {
        switch (currentState) {
            case REASONING:
                // Check if reasoning produced actionable results
                if (context.getLatestThoughtProcess() != null && 
                    context.getLatestThoughtProcess().getSteps() != null &&
                    !context.getLatestThoughtProcess().getSteps().isEmpty()) {
                    return ReActState.ACTING;
                }
                return ReActState.FAILED;
                
            case ACTING:
                // Check if actions were executed
                if (context.getLatestActionResults() != null && !context.getLatestActionResults().isEmpty()) {
                    return ReActState.OBSERVING;
                }
                return ReActState.FAILED;
                
            case OBSERVING:
                // Check if observation indicates completion or more reasoning needed
                if (context.getLatestObservation() != null) {
                    if (context.getLatestObservation().isFinalResult()) {
                        return ReActState.COMPLETED;
                    } else if (context.getLatestObservation().isRequiresMoreReasoning()) {
                        return ReActState.REASONING;
                    }
                }
                return ReActState.FAILED;
                
            default:
                return ReActState.FAILED;
        }
    }
    
    /**
     * Creates a completed result.
     */
    public ReActResult createCompletedResult(ReActContext context, String result) {
        ReActResult reactResult = new ReActResult();
        reactResult.setCompleted(true);
        reactResult.setCompletionReason("ReAct cycle completed successfully");
        reactResult.setEndTime(LocalDateTime.now());
        return reactResult;
    }
    
    /**
     * Creates a failed result.
     */
    public ReActResult createFailedResult(ReActContext context, Exception error) {
        ReActResult reactResult = new ReActResult();
        reactResult.setError(error);
        reactResult.setSuccess(false);
        reactResult.setEndTime(LocalDateTime.now());
        return reactResult;
    }
    
    /**
     * Creates a new result for tracking.
     */
    public ReActResult createNewResult(ReActContext context) {
        ReActResult result = new ReActResult();
        result.setStartTime(LocalDateTime.now());
        result.setEndTime(LocalDateTime.now());
        result.setIterationCount(context.getCurrentIteration());
        result.setStateHistory(new ArrayList<>());
        result.setErrorHistory(new ArrayList<>());
        return result;
    }
    
    /**
     * Checks if the context is valid for ReAct execution.
     */
    public boolean isValidContext(ReActContext context) {
        return context != null && 
               context.getConversationId() != null && 
               context.getQuery() != null && 
               !context.getQuery().trim().isEmpty() &&
               context.getMaxIterations() > 0;
    }
    
    /**
     * Checks if the maximum iterations have been reached.
     */
    public boolean isMaxIterationsReached(ReActContext context) {
        return context.getCurrentIteration() >= context.getMaxIterations();
    }
}