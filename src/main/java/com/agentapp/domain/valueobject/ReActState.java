package com.agentapp.domain.valueobject;

/**
 * Value object representing the current state of a ReAct cycle.
 * 
 * The ReAct pattern follows these states:
 * - IDLE: Agent is not currently executing a ReAct cycle
 * - REASONING: Agent is reasoning about the problem
 * - ACTING: Agent is executing actions based on reasoning
 * - OBSERVING: Agent is observing the results of actions
 * - COMPLETED: ReAct cycle has completed successfully
 * - FAILED: ReAct cycle has failed
 */
public enum ReActState {
    IDLE,
    REASONING,
    ACTING,
    OBSERVING,
    COMPLETED,
    FAILED
}
