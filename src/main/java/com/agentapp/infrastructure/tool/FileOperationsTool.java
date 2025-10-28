package com.agentapp.infrastructure.tool;

import com.agentapp.domain.entity.Tool;
import com.agentapp.domain.valueobject.ToolResult;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * File Operations Tool for file system operations.
 * Supports read, write, list, delete, and exists operations.
 */
@Component
public class FileOperationsTool extends Tool {
    
    private static final String WORKSPACE_DIR = System.getProperty("user.dir");
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
    
    public FileOperationsTool() {
        super("file_operations", "Performs file system operations (read, write, list, delete, exists)", "1.0.0");
    }
    
    @Override
    public ToolResult execute(Map<String, Object> parameters) {
        long startTime = System.currentTimeMillis();
        
        try {
            if (!validateParameters(parameters)) {
                return ToolResult.failure(getName(), "Invalid parameters for file operations tool");
            }
            
            String operation = (String) parameters.get("operation");
            
            String result;
            switch (operation.toLowerCase()) {
                case "read":
                    result = performRead(parameters);
                    break;
                case "write":
                    result = performWrite(parameters);
                    break;
                case "list":
                    result = performList(parameters);
                    break;
                case "delete":
                    result = performDelete(parameters);
                    break;
                case "exists":
                    result = performExists(parameters);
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
            
        } catch (SecurityException e) {
            return ToolResult.failure(getName(), "error", "Security error: " + e.getMessage());
        } catch (IOException e) {
            return ToolResult.failure(getName(), "error", "IO error: " + e.getMessage());
        } catch (Exception e) {
            return ToolResult.failure(getName(), "error", "File operation error: " + e.getMessage());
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
            case "read":
            case "delete":
            case "exists":
                return parameters.containsKey("path");
            case "write":
                return parameters.containsKey("path") && parameters.containsKey("content");
            case "list":
                return parameters.containsKey("path");
            default:
                return false;
        }
    }
    
    @Override
    public String[] getCapabilities() {
        return new String[]{
            "file_operations",
            "file_read",
            "file_write",
            "file_list",
            "file_delete",
            "file_exists",
            "filesystem_access"
        };
    }
    
    private String performRead(Map<String, Object> parameters) throws IOException {
        String pathStr = (String) parameters.get("path");
        Path path = resolvePath(pathStr);
        
        if (!Files.exists(path)) {
            throw new IOException("File not found: " + pathStr);
        }
        
        if (!Files.isRegularFile(path)) {
            throw new IOException("Not a regular file: " + pathStr);
        }
        
        if (Files.size(path) > MAX_FILE_SIZE) {
            throw new IOException("File too large (max 10MB): " + pathStr);
        }
        
        return Files.readString(path);
    }
    
    private String performWrite(Map<String, Object> parameters) throws IOException {
        String pathStr = (String) parameters.get("path");
        String content = (String) parameters.get("content");
        Path path = resolvePath(pathStr);
        
        // Create parent directories if they don't exist
        if (path.getParent() != null && !Files.exists(path.getParent())) {
            Files.createDirectories(path.getParent());
        }
        
        Files.writeString(path, content);
        
        return "File written successfully: " + pathStr + " (" + content.length() + " characters)";
    }
    
    private String performList(Map<String, Object> parameters) throws IOException {
        String pathStr = (String) parameters.get("path");
        Path path = resolvePath(pathStr);
        
        if (!Files.exists(path)) {
            throw new IOException("Directory not found: " + pathStr);
        }
        
        if (!Files.isDirectory(path)) {
            throw new IOException("Not a directory: " + pathStr);
        }
        
        List<String> entries = Files.list(path)
            .map(p -> {
                String name = p.getFileName().toString();
                if (Files.isDirectory(p)) {
                    return name + "/";
                }
                return name;
            })
            .sorted()
            .collect(Collectors.toList());
        
        return String.join("\n", entries);
    }
    
    private String performDelete(Map<String, Object> parameters) throws IOException {
        String pathStr = (String) parameters.get("path");
        Path path = resolvePath(pathStr);
        
        if (!Files.exists(path)) {
            throw new IOException("File not found: " + pathStr);
        }
        
        if (Files.isDirectory(path)) {
            throw new IOException("Cannot delete directories (safety restriction): " + pathStr);
        }
        
        Files.delete(path);
        
        return "File deleted successfully: " + pathStr;
    }
    
    private String performExists(Map<String, Object> parameters) {
        String pathStr = (String) parameters.get("path");
        Path path = resolvePath(pathStr);
        
        boolean exists = Files.exists(path);
        
        if (exists) {
            if (Files.isDirectory(path)) {
                return "Directory exists: " + pathStr;
            } else {
                return "File exists: " + pathStr;
            }
        } else {
            return "Does not exist: " + pathStr;
        }
    }
    
    private Path resolvePath(String pathStr) {
        Path path = Paths.get(pathStr);
        
        // If path is relative, resolve it against workspace directory
        if (!path.isAbsolute()) {
            path = Paths.get(WORKSPACE_DIR, pathStr);
        }
        
        // Normalize the path to prevent directory traversal attacks
        path = path.normalize();
        
        // Security check: ensure path is within workspace directory
        if (!path.startsWith(WORKSPACE_DIR)) {
            throw new SecurityException("Access denied: path is outside workspace directory");
        }
        
        return path;
    }
}

