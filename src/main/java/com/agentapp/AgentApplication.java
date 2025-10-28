package com.agentapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class for the Agent Application.
 * 
 * This application implements the ReAct (Reasoning and Acting) pattern
 * for creating intelligent conversational agents that can reason about
 * tasks and take actions using various tools and LLM providers.
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
public class AgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentApplication.class, args);
    }
}
