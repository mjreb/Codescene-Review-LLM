package com.agentapp.domain.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

/**
 * ThoughtProcess represents a complete reasoning process undertaken by the agent.
 * It contains a series of reasoning steps and potentially a final answer or an action to take.
 */
public class ThoughtProcess {
    private String id;
    private String query;
    private List<ReasoningStep> steps;
    private String finalAnswer;
    private LocalDateTime createdAt;

    // Constructors
    public ThoughtProcess() {
        this.steps = new ArrayList<>();
    }

    public ThoughtProcess(String id, String query, List<ReasoningStep> steps, String finalAnswer, LocalDateTime createdAt) {
        this.id = id;
        this.query = query;
        this.steps = steps != null ? new ArrayList<>(steps) : new ArrayList<>();
        this.finalAnswer = finalAnswer;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public List<ReasoningStep> getSteps() { return steps; }
    public void setSteps(List<ReasoningStep> steps) { this.steps = steps; }

    public String getFinalAnswer() { return finalAnswer; }
    public void setFinalAnswer(String finalAnswer) { this.finalAnswer = finalAnswer; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /**
     * Creates a new ThoughtProcess with an initial query.
     */
    public static ThoughtProcess create(String query) {
        ThoughtProcess thoughtProcess = new ThoughtProcess();
        thoughtProcess.setId(UUID.randomUUID().toString());
        thoughtProcess.setQuery(query);
        thoughtProcess.setCreatedAt(LocalDateTime.now());
        return thoughtProcess;
    }

    /**
     * Adds a reasoning step to the thought process.
     */
    public void addStep(ReasoningStep step) {
        if (this.steps == null) {
            this.steps = new ArrayList<>();
        }
        this.steps.add(step);
    }

    /**
     * Checks if this thought process has concluded with a final answer.
     */
    public boolean isFinalAnswer() {
        return finalAnswer != null && !finalAnswer.trim().isEmpty();
    }

    /**
     * Gets the latest reasoning step.
     */
    public ReasoningStep getLatestStep() {
        if (steps != null && !steps.isEmpty()) {
            return steps.get(steps.size() - 1);
        }
        return null;
    }

    /**
     * Creates a copy of the ThoughtProcess.
     */
    public ThoughtProcess copy() {
        List<ReasoningStep> copiedSteps = new ArrayList<>();
        if (this.steps != null) {
            for (ReasoningStep step : this.steps) {
                copiedSteps.add(step.copy());
            }
        }
        return new ThoughtProcess(this.id, this.query, copiedSteps, this.finalAnswer, this.createdAt);
    }
}