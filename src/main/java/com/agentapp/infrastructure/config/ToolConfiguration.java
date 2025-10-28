package com.agentapp.infrastructure.config;

import com.agentapp.application.port.ToolRegistryPort;
import com.agentapp.infrastructure.tool.CalculatorTool;
import com.agentapp.infrastructure.tool.FileOperationsTool;
import com.agentapp.infrastructure.tool.WebSearchTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

/**
 * Configuration class for tool registration and management.
 * Registers all available tools on application startup.
 */
@Configuration
public class ToolConfiguration {
    
    private static final Logger logger = LoggerFactory.getLogger(ToolConfiguration.class);
    
    private final ToolRegistryPort toolRegistry;
    private final CalculatorTool calculatorTool;
    private final FileOperationsTool fileOperationsTool;
    private final WebSearchTool webSearchTool;
    
    public ToolConfiguration(ToolRegistryPort toolRegistry,
                            CalculatorTool calculatorTool,
                            FileOperationsTool fileOperationsTool,
                            WebSearchTool webSearchTool) {
        this.toolRegistry = toolRegistry;
        this.calculatorTool = calculatorTool;
        this.fileOperationsTool = fileOperationsTool;
        this.webSearchTool = webSearchTool;
    }
    
    /**
     * Registers all tools when the application is ready.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void registerTools() {
        logger.info("Registering tools...");
        
        try {
            // Register Calculator Tool
            toolRegistry.registerTool(calculatorTool);
            logger.info("Registered tool: {}", calculatorTool.getName());
            
            // Register File Operations Tool
            toolRegistry.registerTool(fileOperationsTool);
            logger.info("Registered tool: {}", fileOperationsTool.getName());
            
            // Register Web Search Tool
            toolRegistry.registerTool(webSearchTool);
            logger.info("Registered tool: {}", webSearchTool.getName());
            
            logger.info("Tool registration completed. Total tools: {}", toolRegistry.getToolCount());
            
        } catch (Exception e) {
            logger.error("Error registering tools", e);
            throw new RuntimeException("Failed to register tools", e);
        }
    }
}

