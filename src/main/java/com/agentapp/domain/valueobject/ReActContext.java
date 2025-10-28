package com.agentapp.domain.valueobject;

import com.agentapp.domain.entity.ThoughtProcess;
import com.agentapp.domain.entity.ActionPlan;
import com.agentapp.domain.entity.ActionResult;
import com.agentapp.domain.entity.Observation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

/**
 * ReActContext contains context information for ReAct cycles.
 * This is a value object that encapsulates the context for reasoning and acting.
 */
public class ReActContext {
    
    private String id;
    private UUID conversationId;
    private String query;
    private Map<String, Object> parameters;
    private LocalDateTime createdAt;
    private int maxIterations;
    private int currentIteration;
    private List<ThoughtProcess> thoughtProcesses;
    private ActionPlan actionPlan;
    private List<ActionResult> actionResults;
    private List<Observation> observations;
    private Map<String, Object> metadata;
    
    // Constructors
    public ReActContext() {
        this.thoughtProcesses = new ArrayList<>();
        this.actionResults = new ArrayList<>();
        this.observations = new ArrayList<>();
        this.parameters = new HashMap<>();
        this.metadata = new HashMap<>();
    }
    
    public ReActContext(String id, UUID conversationId, String query, Map<String, Object> parameters,
                       LocalDateTime createdAt, int maxIterations, int currentIteration,
                       List<ThoughtProcess> thoughtProcesses, ActionPlan actionPlan,
                       List<ActionResult> actionResults, List<Observation> observations,
                       Map<String, Object> metadata) {
        this.id = id;
        this.conversationId = conversationId;
        this.query = query;
        this.parameters = parameters != null ? new HashMap<>(parameters) : new HashMap<>();
        this.createdAt = createdAt;
        this.maxIterations = maxIterations;
        this.currentIteration = currentIteration;
        this.thoughtProcesses = thoughtProcesses != null ? new ArrayList<>(thoughtProcesses) : new ArrayList<>();
        this.actionPlan = actionPlan;
        this.actionResults = actionResults != null ? new ArrayList<>(actionResults) : new ArrayList<>();
        this.observations = observations != null ? new ArrayList<>(observations) : new ArrayList<>();
        this.metadata = metadata != null ? new HashMap<>(metadata) : new HashMap<>();
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public UUID getConversationId() { return conversationId; }
    public void setConversationId(UUID conversationId) { this.conversationId = conversationId; }
    
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    
    public Map<String, Object> getParameters() { return parameters; }
    public void setParameters(Map<String, Object> parameters) { this.parameters = parameters; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public int getMaxIterations() { return maxIterations; }
    public void setMaxIterations(int maxIterations) { this.maxIterations = maxIterations; }
    
    public int getCurrentIteration() { return currentIteration; }
    public void setCurrentIteration(int currentIteration) { this.currentIteration = currentIteration; }
    
    public List<ThoughtProcess> getThoughtProcesses() { return thoughtProcesses; }
    public void setThoughtProcesses(List<ThoughtProcess> thoughtProcesses) { this.thoughtProcesses = thoughtProcesses; }
    
    public ActionPlan getActionPlan() { return actionPlan; }
    public void setActionPlan(ActionPlan actionPlan) { this.actionPlan = actionPlan; }
    
    public List<ActionResult> getActionResults() { return actionResults; }
    public void setActionResults(List<ActionResult> actionResults) { this.actionResults = actionResults; }
    
    public List<Observation> getObservations() { return observations; }
    public void setObservations(List<Observation> observations) { this.observations = observations; }
    
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    
    /**
     * Creates a basic ReAct context.
     */
    public static ReActContext create(UUID conversationId, String query) {
        ReActContext context = new ReActContext();
        context.setId(UUID.randomUUID().toString());
        context.setConversationId(conversationId);
        context.setQuery(query);
        context.setCreatedAt(LocalDateTime.now());
        context.setMaxIterations(10);
        context.setCurrentIteration(0);
        return context;
    }
    
    /**
     * Creates a ReAct context with parameters.
     */
    public static ReActContext create(UUID conversationId, String query, Map<String, Object> parameters) {
        ReActContext context = new ReActContext();
        context.setId(UUID.randomUUID().toString());
        context.setConversationId(conversationId);
        context.setQuery(query);
        context.setParameters(parameters);
        context.setCreatedAt(LocalDateTime.now());
        context.setMaxIterations(10);
        context.setCurrentIteration(0);
        return context;
    }
    
    /**
     * Adds a thought process to the context.
     */
    public void addThoughtProcess(ThoughtProcess thoughtProcess) {
        if (thoughtProcesses == null) {
            thoughtProcesses = new ArrayList<>();
        }
        thoughtProcesses.add(thoughtProcess);
    }
    
    /**
     * Gets the latest thought process.
     */
    public ThoughtProcess getLatestThoughtProcess() {
        if (thoughtProcesses == null || thoughtProcesses.isEmpty()) {
            return null;
        }
        return thoughtProcesses.get(thoughtProcesses.size() - 1);
    }
    
    /**
     * Adds action results to the context.
     */
    public void addActionResults(List<ActionResult> results) {
        if (actionResults == null) {
            actionResults = new ArrayList<>();
        }
        actionResults.addAll(results);
    }
    
    /**
     * Gets the latest action results.
     */
    public List<ActionResult> getLatestActionResults() {
        if (actionResults == null || actionResults.isEmpty()) {
            return new ArrayList<>();
        }
        return actionResults;
    }
    
    /**
     * Adds an observation to the context.
     */
    public void addObservations(Observation observation) {
        if (observations == null) {
            observations = new ArrayList<>();
        }
        observations.add(observation);
    }
    
    /**
     * Gets the latest observation.
     */
    public Observation getLatestObservation() {
        if (observations == null || observations.isEmpty()) {
            return null;
        }
        return observations.get(observations.size() - 1);
    }
    
    /**
     * Adds metadata to the context.
     */
    public void addMetadata(String key, Object value) {
        if (metadata == null) {
            metadata = new HashMap<>();
        }
        metadata.put(key, value);
    }
    
    /**
     * Gets metadata value by key.
     */
    public Object getMetadata(String key) {
        return metadata != null ? metadata.get(key) : null;
    }
    
    /**
     * Creates a new context with incremented iteration.
     */
    public ReActContext nextIteration() {
        return new ReActContext(
            this.id,
            this.conversationId,
            this.query,
            this.parameters,
            this.createdAt,
            this.maxIterations,
            this.currentIteration + 1,
            this.thoughtProcesses,
            this.actionPlan,
            this.actionResults,
            this.observations,
            this.metadata
        );
    }
    
    /**
     * Checks if the maximum iterations have been reached.
     */
    public boolean isMaxIterationsReached() {
        return currentIteration >= maxIterations;
    }
    
    /**
     * Gets the total number of thought processes.
     */
    public int getThoughtProcessCount() {
        return thoughtProcesses != null ? thoughtProcesses.size() : 0;
    }
    
    /**
     * Gets the total number of action results.
     */
    public int getActionResultCount() {
        return actionResults != null ? actionResults.size() : 0;
    }
    
    /**
     * Gets the total number of observations.
     */
    public int getObservationCount() {
        return observations != null ? observations.size() : 0;
    }
    
    /**
     * Validates the ReAct context.
     */
    public boolean isValid() {
        if (conversationId == null) {
            return false;
        }
        
        if (query == null || query.trim().isEmpty()) {
            return false;
        }
        
        if (createdAt == null) {
            return false;
        }
        
        if (maxIterations <= 0) {
            return false;
        }
        
        if (currentIteration < 0) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Creates a copy of the ReAct context.
     */
    public ReActContext copy() {
        List<ThoughtProcess> copiedThoughtProcesses = new ArrayList<>();
        if (thoughtProcesses != null) {
            for (ThoughtProcess tp : thoughtProcesses) {
                copiedThoughtProcesses.add(tp.copy());
            }
        }
        
        List<ActionResult> copiedActionResults = new ArrayList<>();
        if (actionResults != null) {
            for (ActionResult ar : actionResults) {
                copiedActionResults.add(ar.copy());
            }
        }
        
        List<Observation> copiedObservations = new ArrayList<>();
        if (observations != null) {
            for (Observation obs : observations) {
                copiedObservations.add(obs.copy());
            }
        }
        
        Map<String, Object> copiedParameters = new HashMap<>();
        if (parameters != null) {
            copiedParameters.putAll(parameters);
        }
        
        Map<String, Object> copiedMetadata = new HashMap<>();
        if (metadata != null) {
            copiedMetadata.putAll(metadata);
        }
        
        return new ReActContext(
            this.id,
            this.conversationId,
            this.query,
            copiedParameters,
            this.createdAt,
            this.maxIterations,
            this.currentIteration,
            copiedThoughtProcesses,
            this.actionPlan,
            copiedActionResults,
            copiedObservations,
            copiedMetadata
        );
    }
}
