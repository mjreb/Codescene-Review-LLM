package com.agentapp.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Observation represents the information gathered by the agent after executing actions.
 * It helps the agent to decide the next reasoning step or if the goal is achieved.
 */
public class Observation {
    private String id;
    private String observationText;
    private boolean isFinalResult;
    private boolean requiresMoreReasoning;
    private LocalDateTime createdAt;

    // Constructors
    public Observation() {}

    public Observation(String id, String observationText, boolean isFinalResult, boolean requiresMoreReasoning, LocalDateTime createdAt) {
        this.id = id;
        this.observationText = observationText;
        this.isFinalResult = isFinalResult;
        this.requiresMoreReasoning = requiresMoreReasoning;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getObservationText() { return observationText; }
    public void setObservationText(String observationText) { this.observationText = observationText; }

    public boolean isFinalResult() { return isFinalResult; }
    public void setFinalResult(boolean isFinalResult) { this.isFinalResult = isFinalResult; }

    public boolean isRequiresMoreReasoning() { return requiresMoreReasoning; }
    public void setRequiresMoreReasoning(boolean requiresMoreReasoning) { this.requiresMoreReasoning = requiresMoreReasoning; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /**
     * Creates a new Observation.
     */
    public static Observation create(String observationText, boolean isFinalResult, boolean requiresMoreReasoning) {
        Observation observation = new Observation();
        observation.setId(UUID.randomUUID().toString());
        observation.setObservationText(observationText);
        observation.setFinalResult(isFinalResult);
        observation.setRequiresMoreReasoning(requiresMoreReasoning);
        observation.setCreatedAt(LocalDateTime.now());
        return observation;
    }

    /**
     * Creates a copy of the Observation.
     */
    public Observation copy() {
        return new Observation(this.id, this.observationText, this.isFinalResult, this.requiresMoreReasoning, this.createdAt);
    }
}