package com.agentapp.infrastructure.tool;

import com.agentapp.domain.entity.Tool;
import com.agentapp.domain.valueobject.ToolResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Calculator Tool for mathematical operations.
 * Supports basic arithmetic operations: add, subtract, multiply, divide, power, sqrt.
 */
@Component
public class CalculatorTool extends Tool {
    
    public CalculatorTool() {
        super("calculator", "Performs mathematical calculations and arithmetic operations", "1.0.0");
    }
    
    @Override
    public ToolResult execute(Map<String, Object> parameters) {
        long startTime = System.currentTimeMillis();
        
        try {
            if (!validateParameters(parameters)) {
                return ToolResult.failure(getName(), "Invalid parameters for calculator tool");
            }
            
            String operation = (String) parameters.get("operation");
            
            String result;
            switch (operation.toLowerCase()) {
                case "add":
                    result = performAdd(parameters);
                    break;
                case "subtract":
                    result = performSubtract(parameters);
                    break;
                case "multiply":
                    result = performMultiply(parameters);
                    break;
                case "divide":
                    result = performDivide(parameters);
                    break;
                case "power":
                    result = performPower(parameters);
                    break;
                case "sqrt":
                    result = performSqrt(parameters);
                    break;
                default:
                    return ToolResult.failure(getName(), "Unsupported operation: " + operation);
            }
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            ToolResult toolResult = ToolResult.success(getName(), operation, result);
            toolResult.setId(UUID.randomUUID().toString());
            toolResult.setExecutionTimeMs(executionTime);
            toolResult.setTimestamp(LocalDateTime.now());
            
            return toolResult;
            
        } catch (Exception e) {
            return ToolResult.failure(getName(), "error", "Calculator error: " + e.getMessage());
        }
    }
    
    @Override
    public boolean validateParameters(Map<String, Object> parameters) {
        if (parameters == null || parameters.isEmpty()) {
            return false;
        }
        
        if (!parameters.containsKey("operation")) {
            return false;
        }
        
        String operation = (String) parameters.get("operation");
        
        // Validate based on operation type
        switch (operation.toLowerCase()) {
            case "add":
            case "subtract":
            case "multiply":
            case "divide":
            case "power":
                return parameters.containsKey("a") && parameters.containsKey("b");
            case "sqrt":
                return parameters.containsKey("value");
            default:
                return false;
        }
    }
    
    @Override
    public String[] getCapabilities() {
        return new String[]{
            "mathematical_operations",
            "arithmetic",
            "calculation",
            "add",
            "subtract",
            "multiply",
            "divide",
            "power",
            "sqrt"
        };
    }
    
    private String performAdd(Map<String, Object> parameters) {
        BigDecimal a = getBigDecimal(parameters.get("a"));
        BigDecimal b = getBigDecimal(parameters.get("b"));
        return a.add(b).toString();
    }
    
    private String performSubtract(Map<String, Object> parameters) {
        BigDecimal a = getBigDecimal(parameters.get("a"));
        BigDecimal b = getBigDecimal(parameters.get("b"));
        return a.subtract(b).toString();
    }
    
    private String performMultiply(Map<String, Object> parameters) {
        BigDecimal a = getBigDecimal(parameters.get("a"));
        BigDecimal b = getBigDecimal(parameters.get("b"));
        return a.multiply(b).toString();
    }
    
    private String performDivide(Map<String, Object> parameters) {
        BigDecimal a = getBigDecimal(parameters.get("a"));
        BigDecimal b = getBigDecimal(parameters.get("b"));
        
        if (b.compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("Division by zero");
        }
        
        return a.divide(b, MathContext.DECIMAL128).toString();
    }
    
    private String performPower(Map<String, Object> parameters) {
        double a = getDouble(parameters.get("a"));
        double b = getDouble(parameters.get("b"));
        return String.valueOf(Math.pow(a, b));
    }
    
    private String performSqrt(Map<String, Object> parameters) {
        double value = getDouble(parameters.get("value"));
        
        if (value < 0) {
            throw new ArithmeticException("Cannot calculate square root of negative number");
        }
        
        return String.valueOf(Math.sqrt(value));
    }
    
    private BigDecimal getBigDecimal(Object value) {
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        } else if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        } else if (value instanceof String) {
            return new BigDecimal((String) value);
        } else {
            throw new IllegalArgumentException("Cannot convert to BigDecimal: " + value);
        }
    }
    
    private double getDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        } else if (value instanceof String) {
            return Double.parseDouble((String) value);
        } else {
            throw new IllegalArgumentException("Cannot convert to double: " + value);
        }
    }
}

