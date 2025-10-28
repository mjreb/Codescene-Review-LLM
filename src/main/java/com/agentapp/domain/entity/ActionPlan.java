package com.agentapp.domain.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

/**
 * ActionPlan represents a structured plan of actions to be executed by the agent.
 * It is derived from a ThoughtProcess and contains one or more ActionSteps.
 */
public class ActionPlan {
    private String id;
    private String thoughtProcessId; // Link to the thought process that generated this plan
    private List<ActionStep> actions;
    private LocalDateTime createdAt;

    // Constructors
    public ActionPlan() {
        this.actions = new ArrayList<>();
    }

    public ActionPlan(String id, String thoughtProcessId, List<ActionStep> actions, LocalDateTime createdAt) {
        this.id = id;
        this.thoughtProcessId = thoughtProcessId;
        this.actions = actions != null ? new ArrayList<>(actions) : new ArrayList<>();
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getThoughtProcessId() { return thoughtProcessId; }
    public void setThoughtProcessId(String thoughtProcessId) { this.thoughtProcessId = thoughtProcessId; }

    public List<ActionStep> getActions() { return actions; }
    public void setActions(List<ActionStep> actions) { this.actions = actions; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /**
     * Creates a new ActionPlan.
     */
    public static ActionPlan create(String thoughtProcessId) {
        ActionPlan plan = new ActionPlan();
        plan.setId(UUID.randomUUID().toString());
        plan.setThoughtProcessId(thoughtProcessId);
        plan.setCreatedAt(LocalDateTime.now());
        return plan;
    }

    /**
     * Adds an action step to the plan.
     */
    public void addAction(ActionStep actionStep) {
        if (this.actions == null) {
            this.actions = new ArrayList<>();
        }
        this.actions.add(actionStep);
    }

    /**
     * Checks if the action plan is empty.
     */
    public boolean isEmpty() {
        return actions == null || actions.isEmpty();
    }

    /**
     * Creates a copy of the ActionPlan.
     */
    public ActionPlan copy() {
        List<ActionStep> copiedActions = new ArrayList<>();
        if (this.actions != null) {
            for (ActionStep step : this.actions) {
                copiedActions.add(step.copy());
            }
        }
        return new ActionPlan(this.id, this.thoughtProcessId, copiedActions, this.createdAt);
    }
}