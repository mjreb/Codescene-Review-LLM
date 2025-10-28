package com.agentapp;

import com.agentapp.domain.entity.Agent;
import com.agentapp.domain.entity.Conversation;
import com.agentapp.domain.entity.Message;
import com.agentapp.domain.valueobject.ConversationStatus;
import com.agentapp.domain.valueobject.MessageType;
import com.agentapp.domain.valueobject.ReActContext;
import com.agentapp.domain.valueobject.ReActState;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic tests for the Agent Application to verify Phase 1 setup.
 */
class AgentApplicationTests {

    @Test
    void testAgentCreation() {
        // Test basic agent creation
        Agent agent = new Agent("TestAgent", "A test agent for unit testing");
        
        assertNotNull(agent.getId());
        assertEquals("TestAgent", agent.getName());
        assertEquals("A test agent for unit testing", agent.getDescription());
        assertEquals(ReActState.IDLE, agent.getCurrentState());
        assertNotNull(agent.getCreatedAt());
        assertNotNull(agent.getLastActiveAt());
    }

    @Test
    void testConversationCreation() {
        // Test basic conversation creation
        Agent agent = new Agent("TestAgent", "A test agent");
        Conversation conversation = new Conversation("user123", agent);
        
        assertNotNull(conversation.getId());
        assertEquals("user123", conversation.getUserId());
        assertEquals(agent, conversation.getAgent());
        assertEquals(ConversationStatus.ACTIVE, conversation.getStatus());
        assertTrue(conversation.getMessages().isEmpty());
        assertNotNull(conversation.getCreatedAt());
        assertNotNull(conversation.getUpdatedAt());
    }

    @Test
    void testMessageCreation() {
        // Test basic message creation
        UUID conversationId = UUID.randomUUID();
        Message message = new Message(conversationId, "Hello, agent!", MessageType.USER);
        
        assertNotNull(message.getId());
        assertEquals(conversationId, message.getConversationId());
        assertEquals("Hello, agent!", message.getContent());
        assertEquals(MessageType.USER, message.getType());
        assertTrue(message.isUserMessage());
        assertFalse(message.isAgentMessage());
        assertFalse(message.isSystemMessage());
        assertNotNull(message.getTimestamp());
    }

    @Test
    void testReActContextCreation() {
        // Test ReAct context creation
        UUID conversationId = UUID.randomUUID();
        String query = "What is the weather like?";
        Map<String, Object> parameters = Map.of("location", "New York", "units", "celsius");
        
        ReActContext context = ReActContext.create(conversationId, query, parameters);
        
        assertEquals(conversationId, context.getConversationId());
        assertEquals(query, context.getQuery());
        assertEquals(parameters, context.getParameters());
        assertEquals(0, context.getCurrentIteration());
        assertEquals(10, context.getMaxIterations());
        assertFalse(context.isMaxIterationsReached());
        assertNotNull(context.getCreatedAt());
    }

    @Test
    void testReActContextIteration() {
        // Test ReAct context iteration
        UUID conversationId = UUID.randomUUID();
        ReActContext context = ReActContext.create(conversationId, "test query");
        
        assertEquals(0, context.getCurrentIteration());
        assertFalse(context.isMaxIterationsReached());
        
        ReActContext nextContext = context.nextIteration();
        assertEquals(1, nextContext.getCurrentIteration());
        assertFalse(nextContext.isMaxIterationsReached());
        
        // Test max iterations - create a context and manually set max iterations
        ReActContext maxContext = ReActContext.create(conversationId, "test query");
        maxContext.setMaxIterations(2);
        maxContext.setCurrentIteration(2);
        assertTrue(maxContext.isMaxIterationsReached());
    }

    @Test
    void testConversationMessageManagement() {
        // Test conversation message management
        Agent agent = new Agent("TestAgent", "A test agent");
        Conversation conversation = new Conversation("user123", agent);
        
        // Add user message
        Message userMessage = new Message(conversation.getId(), "Hello!", MessageType.USER);
        conversation.addMessage(userMessage);
        
        assertEquals(1, conversation.getMessageCount());
        assertEquals(userMessage, conversation.getLastMessage());
        
        // Add agent message
        Message agentMessage = new Message(conversation.getId(), "Hi there!", MessageType.AGENT);
        conversation.addMessage(agentMessage);
        
        assertEquals(2, conversation.getMessageCount());
        assertEquals(agentMessage, conversation.getLastMessage());
    }

    @Test
    void testConversationStatusUpdate() {
        // Test conversation status updates
        Agent agent = new Agent("TestAgent", "A test agent");
        Conversation conversation = new Conversation("user123", agent);
        
        assertEquals(ConversationStatus.ACTIVE, conversation.getStatus());
        
        conversation.updateStatus(ConversationStatus.COMPLETED);
        assertEquals(ConversationStatus.COMPLETED, conversation.getStatus());
    }

    @Test
    void testAgentStateUpdate() {
        // Test agent state updates
        Agent agent = new Agent("TestAgent", "A test agent");
        
        assertEquals(ReActState.IDLE, agent.getCurrentState());
        
        agent.updateState(ReActState.REASONING);
        assertEquals(ReActState.REASONING, agent.getCurrentState());
        
        agent.updateState(ReActState.ACTING);
        assertEquals(ReActState.ACTING, agent.getCurrentState());
    }
}
