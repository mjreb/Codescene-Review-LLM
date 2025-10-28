package com.agentapp.domain.valueobject;

/**
 * Value object representing the type of a message.
 * 
 * Messages can be from different sources:
 * - USER: Message from the user
 * - AGENT: Message from the agent
 * - SYSTEM: System-generated message
 */
public enum MessageType {
    USER,
    AGENT,
    SYSTEM
}
