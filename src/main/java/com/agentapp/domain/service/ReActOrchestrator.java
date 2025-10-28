package com.agentapp.domain.service;

import com.agentapp.domain.valueobject.ReActContext;
import com.agentapp.domain.valueobject.ReActResult;
import com.agentapp.domain.valueobject.ReActState;
import com.agentapp.domain.entity.ThoughtProcess;
import com.agentapp.domain.entity.ActionPlan;
import com.agentapp.domain.entity.ActionResult;
import com.agentapp.domain.entity.Observation;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ReAct Orchestrator coordinates the reasoning and acting cycles.
 * Manages the overall ReAct pattern execution.
 */
@Service
public class ReActOrchestrator {
    
    private final ReasoningEngine reasoningEngine;
    private final ActingEngine actingEngine;
    private final ReActStateManager stateManager;
    
    public ReActOrchestrator(ReasoningEngine reasoningEngine, 
                            ActingEngine actingEngine,
                            ReActStateManager stateManager) {
        this.reasoningEngine = reasoningEngine;
        this.actingEngine = actingEngine;
        this.stateManager = stateManager;
    }
    
    /**
     * Executes a complete ReAct cycle.
     */
    public ReActResult executeReActCycle(ReActContext context) {
        ReActResult result = new ReActResult();
        result.setId(java.util.UUID.randomUUID().toString());
        result.setStartTime(LocalDateTime.now());
        result.setContext(context);
        result.setStateHistory(new ArrayList<>());
        result.setErrorHistory(new ArrayList<>());
        result.setMetadata(new java.util.HashMap<>());
        
        try {
            ReActState currentState = ReActState.REASONING;
            result.addState(currentState);
            
            while (!result.isCompleted() && !context.isMaxIterationsReached()) {
                switch (currentState) {
                    case REASONING:
                        currentState = executeReasoningPhase(context, result);
                        break;
                    case ACTING:
                        currentState = executeActingPhase(context, result);
                        break;
                    case OBSERVING:
                        currentState = executeObservingPhase(context, result);
                        break;
                    case COMPLETED:
                        result.setCompleted(true);
                        result.setSuccess(true);
                        result.setCompletionReason("ReAct cycle completed successfully");
                        break;
                    case FAILED:
                        result.setCompleted(true);
                        result.setSuccess(false);
                        result.setCompletionReason("ReAct cycle failed");
                        break;
                }
                
                result.addState(currentState);
                context = context.nextIteration();
            }
            
            if (!result.isCompleted()) {
                result.setCompleted(true);
                result.setSuccess(false);
                result.setCompletionReason("Maximum iterations reached");
            }
            
        } catch (Exception e) {
            result.setCompleted(true);
            result.setSuccess(false);
            result.setError(e);
            result.setErrorMessage("ReAct cycle failed with exception: " + e.getMessage());
            result.addError(e.getMessage());
        }
        
        result.setEndTime(LocalDateTime.now());
        result.setIterationCount(context.getCurrentIteration());
        return result;
    }
    
    /**
     * Executes the reasoning phase.
     */
    private ReActState executeReasoningPhase(ReActContext context, ReActResult result) {
        try {
            ThoughtProcess thoughtProcess = reasoningEngine.reason(context);
            context.addThoughtProcess(thoughtProcess);
            
            if (reasoningEngine.hasFinalAnswer(thoughtProcess)) {
                result.setResult(thoughtProcess.getFinalAnswer());
                return ReActState.COMPLETED;
            } else if (reasoningEngine.requiresAction(thoughtProcess)) {
                return ReActState.ACTING;
            } else {
                return ReActState.FAILED;
            }
        } catch (Exception e) {
            result.addError("Reasoning phase failed: " + e.getMessage());
            return ReActState.FAILED;
        }
    }
    
    /**
     * Executes the acting phase.
     */
    private ReActState executeActingPhase(ReActContext context, ReActResult result) {
        try {
            ThoughtProcess latestThought = context.getLatestThoughtProcess();
            if (latestThought == null) {
                return ReActState.FAILED;
            }
            
            ActionPlan actionPlan = actingEngine.createActionPlan(latestThought, context);
            context.setActionPlan(actionPlan);
            
            if (actionPlan.isEmpty()) {
                return ReActState.FAILED;
            }
            
            List<ActionResult> actionResults = actingEngine.executeActionPlan(actionPlan, context);
            context.addActionResults(actionResults);
            
            return ReActState.OBSERVING;
        } catch (Exception e) {
            result.addError("Acting phase failed: " + e.getMessage());
            return ReActState.FAILED;
        }
    }
    
    /**
     * Executes the observing phase.
     */
    private ReActState executeObservingPhase(ReActContext context, ReActResult result) {
        try {
            List<ActionResult> actionResults = context.getLatestActionResults();
            Observation observation = actingEngine.createObservation(actionResults, context);
            context.addObservations(observation);
            
            if (observation.isFinalResult()) {
                result.setResult(observation.getObservationText());
                return ReActState.COMPLETED;
            } else if (observation.isRequiresMoreReasoning()) {
                return ReActState.REASONING;
            } else {
                return ReActState.FAILED;
            }
        } catch (Exception e) {
            result.addError("Observing phase failed: " + e.getMessage());
            return ReActState.FAILED;
        }
    }
}