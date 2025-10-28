package com.agentapp;

import com.agentapp.domain.valueobject.ToolResult;
import com.agentapp.infrastructure.tool.CalculatorTool;
import com.agentapp.infrastructure.tool.FileOperationsTool;
import com.agentapp.infrastructure.tool.WebSearchTool;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the tool framework and basic tool implementations.
 */
class ToolFrameworkTests {

    @Test
    void testCalculatorToolAddition() {
        CalculatorTool calculator = new CalculatorTool();
        
        Map<String, Object> params = new HashMap<>();
        params.put("operation", "add");
        params.put("a", 5);
        params.put("b", 3);
        
        ToolResult result = calculator.execute(params);
        
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertTrue(result.getResult().startsWith("8"));
        assertEquals("calculator", result.getToolName());
    }

    @Test
    void testCalculatorToolSubtraction() {
        CalculatorTool calculator = new CalculatorTool();
        
        Map<String, Object> params = new HashMap<>();
        params.put("operation", "subtract");
        params.put("a", 10);
        params.put("b", 4);
        
        ToolResult result = calculator.execute(params);
        
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertTrue(result.getResult().startsWith("6"));
    }

    @Test
    void testCalculatorToolMultiplication() {
        CalculatorTool calculator = new CalculatorTool();
        
        Map<String, Object> params = new HashMap<>();
        params.put("operation", "multiply");
        params.put("a", 6);
        params.put("b", 7);
        
        ToolResult result = calculator.execute(params);
        
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertTrue(result.getResult().startsWith("42"));
    }

    @Test
    void testCalculatorToolDivision() {
        CalculatorTool calculator = new CalculatorTool();
        
        Map<String, Object> params = new HashMap<>();
        params.put("operation", "divide");
        params.put("a", 20);
        params.put("b", 4);
        
        ToolResult result = calculator.execute(params);
        
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertTrue(result.getResult().startsWith("5"));
    }

    @Test
    void testCalculatorToolDivisionByZero() {
        CalculatorTool calculator = new CalculatorTool();
        
        Map<String, Object> params = new HashMap<>();
        params.put("operation", "divide");
        params.put("a", 10);
        params.put("b", 0);
        
        ToolResult result = calculator.execute(params);
        
        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("Division by zero"));
    }

    @Test
    void testCalculatorToolValidation() {
        CalculatorTool calculator = new CalculatorTool();
        
        assertTrue(calculator.isAvailable());
        assertEquals("calculator", calculator.getName());
        assertEquals("1.0.0", calculator.getVersion());
        
        String[] capabilities = calculator.getCapabilities();
        assertNotNull(capabilities);
        assertTrue(capabilities.length > 0);
        assertTrue(java.util.Arrays.asList(capabilities).contains("arithmetic"));
    }

    @Test
    void testWebSearchTool() {
        WebSearchTool webSearch = new WebSearchTool();
        
        Map<String, Object> params = new HashMap<>();
        params.put("query", "artificial intelligence");
        params.put("max_results", 3);
        
        ToolResult result = webSearch.execute(params);
        
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertTrue(result.getResult().contains("artificial intelligence"));
        assertTrue(result.getResult().contains("Mock Result"));
    }

    @Test
    void testWebSearchToolValidation() {
        WebSearchTool webSearch = new WebSearchTool();
        
        Map<String, Object> validParams = new HashMap<>();
        validParams.put("query", "test query");
        assertTrue(webSearch.validateParameters(validParams));
        
        Map<String, Object> invalidParams = new HashMap<>();
        assertFalse(webSearch.validateParameters(invalidParams));
        
        Map<String, Object> emptyQuery = new HashMap<>();
        emptyQuery.put("query", "");
        assertFalse(webSearch.validateParameters(emptyQuery));
    }

    @Test
    void testFileOperationsToolValidation() {
        FileOperationsTool fileTool = new FileOperationsTool();
        
        assertTrue(fileTool.isAvailable());
        assertEquals("file_operations", fileTool.getName());
        
        String[] capabilities = fileTool.getCapabilities();
        assertNotNull(capabilities);
        assertTrue(java.util.Arrays.asList(capabilities).contains("file_read"));
        assertTrue(java.util.Arrays.asList(capabilities).contains("file_write"));
    }

    @Test
    void testToolCapabilities() {
        CalculatorTool calculator = new CalculatorTool();
        WebSearchTool webSearch = new WebSearchTool();
        FileOperationsTool fileTool = new FileOperationsTool();
        
        // Verify calculator capabilities
        String[] calcCapabilities = calculator.getCapabilities();
        assertTrue(java.util.Arrays.asList(calcCapabilities).contains("mathematical_operations"));
        assertTrue(java.util.Arrays.asList(calcCapabilities).contains("add"));
        assertTrue(java.util.Arrays.asList(calcCapabilities).contains("subtract"));
        
        // Verify web search capabilities
        String[] searchCapabilities = webSearch.getCapabilities();
        assertTrue(java.util.Arrays.asList(searchCapabilities).contains("web_search"));
        assertTrue(java.util.Arrays.asList(searchCapabilities).contains("online_search"));
        
        // Verify file operations capabilities
        String[] fileCapabilities = fileTool.getCapabilities();
        assertTrue(java.util.Arrays.asList(fileCapabilities).contains("file_operations"));
        assertTrue(java.util.Arrays.asList(fileCapabilities).contains("file_read"));
        assertTrue(java.util.Arrays.asList(fileCapabilities).contains("file_write"));
    }
}

