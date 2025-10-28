package com.agentapp.domain.entity;

import com.agentapp.domain.valueobject.ReActContext;
import com.agentapp.domain.valueobject.ReActResult;
import com.agentapp.domain.valueobject.ReActState;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Core domain entity representing an intelligent agent.
 * 
 * The Agent is the central entity that orchestrates the ReAct pattern,
 * managing the reasoning and acting cycles to solve problems and complete tasks.
 */
public class Agent {
    
    private final UUID id;
    private final String name;
    private final String description;
    private ReActState currentState;
    private LocalDateTime createdAt;
    private LocalDateTime lastActiveAt;
    
    public Agent(String name, String description) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.description = description;
        this.currentState = ReActState.IDLE;
        this.createdAt = LocalDateTime.now();
        this.lastActiveAt = LocalDateTime.now();
    }
    
    /**
     * Starts a new ReAct cycle with the given context.
     * 
     * @param context the context for the ReAct cycle
     * @return the result of the ReAct cycle
     */
    public ReActResult startReActCycle(ReActContext context) {
        this.currentState = ReActState.REASONING;
        this.lastActiveAt = LocalDateTime.now();
        
        // TODO: Implement ReAct cycle logic in Phase 2
        ReActResult result = new ReActResult();
        result.setContext(context);
        result.setCompleted(true);
        result.setSuccess(true);
        result.setResult("ReAct cycle started");
        return result;
    }
    
    /**
     * Updates the agent's current state.
     * 
     * @param newState the new state
     */
    public void updateState(ReActState newState) {
        this.currentState = newState;
        this.lastActiveAt = LocalDateTime.now();
    }
    
    // Getters
    public UUID getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public ReActState getCurrentState() {
        return currentState;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getLastActiveAt() {
        return lastActiveAt;
    }
    
    @Override
    public String toString() {
        return "Agent{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", currentState=" + currentState +
                ", lastActiveAt=" + lastActiveAt +
                '}';
    }
}
