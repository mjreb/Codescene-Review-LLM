package com.agentapp.domain.valueobject;

/**
 * Value object representing the status of a conversation.
 * 
 * Conversations can be in one of these states:
 * - ACTIVE: Conversation is ongoing and accepting messages
 * - COMPLETED: Conversation has been completed successfully
 * - FAILED: Conversation failed due to an error
 * - ARCHIVED: Conversation has been archived
 */
public enum ConversationStatus {
    ACTIVE,
    COMPLETED,
    FAILED,
    ARCHIVED
}
