package com.agentapp.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * ReasoningStep represents an individual step in the agent's thought process.
 * It includes the thought, the action (if any), and the observation.
 */
public class ReasoningStep {
    private String id;
    private String thought;
    private String action; // Represents the tool call in "tool_name(param=value)" format
    private String observation;
    private LocalDateTime createdAt;

    // Constructors
    public ReasoningStep() {}

    public ReasoningStep(String id, String thought, String action, String observation, LocalDateTime createdAt) {
        this.id = id;
        this.thought = thought;
        this.action = action;
        this.observation = observation;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getThought() { return thought; }
    public void setThought(String thought) { this.thought = thought; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /**
     * Creates a new ReasoningStep.
     */
    public static ReasoningStep create(String thought, String action, String observation) {
        ReasoningStep step = new ReasoningStep();
        step.setId(UUID.randomUUID().toString());
        step.setThought(thought);
        step.setAction(action);
        step.setObservation(observation);
        step.setCreatedAt(LocalDateTime.now());
        return step;
    }

    /**
     * Checks if this step includes an action.
     */
    public boolean hasAction() {
        return action != null && !action.trim().isEmpty();
    }

    /**
     * Checks if this step includes an observation.
     */
    public boolean hasObservation() {
        return observation != null && !observation.trim().isEmpty();
    }

    /**
     * Creates a copy of the ReasoningStep.
     */
    public ReasoningStep copy() {
        return new ReasoningStep(this.id, this.thought, this.action, this.observation, this.createdAt);
    }
}