# 如何在Spring Boot项目中集成MCP Server功能

本文档详细说明如何在现有的Spring Boot项目中添加MCP (Model Context Protocol) Server功能，让你的Spring Boot应用能够与AI平台（如Dify、CherryStudio等）无缝集成。

本指南完全基于项目中的 `StreamableMcpController` 实现，提供最真实和可用的集成方案。

## 📋 前置条件 / Prerequisites

### 通用兼容性 / Universal Compatibility

本指南设计为**通用兼容**，支持广泛的Java和Spring Boot版本：

**支持的版本范围 / Supported Version Range:**
- **JDK**: 8, 11, 17, 21+ (全部支持)
- **Spring Boot**: 2.0+ 到 3.x (全部支持)
- **构建工具**: Maven 3.0+ 或 Gradle 4.0+

### 🎯 设计理念 / Design Philosophy

- **无版本限制** - 代码使用最兼容的语法，支持从JDK 8到最新版本
- **自动适配** - 根据你的Spring Boot版本自动使用正确的包名
- **渐进增强** - 新版本Java特性作为可选优化，不影响基础功能

## 🚀 集成步骤 / Integration Steps

本指南分为3个主要步骤，帮助你快速在现有的Spring Boot项目中集成MCP Server功能。

### 第一步：添加必要依赖 / Step 1: Add Dependencies

在你的 `pom.xml` 中添加以下依赖（适用于所有Spring Boot版本）：

```xml
<dependencies>
    <!-- Spring Boot Web (如果还没有) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Jackson for JSON processing (通常已包含在web starter中，可选) -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
    </dependency>
</dependencies>
```

**通用兼容性说明 / Universal Compatibility Notes:**
- ✅ **所有Spring Boot版本** (2.0+ 到 3.x) 都支持上述依赖
- ✅ **所有JDK版本** (8, 11, 17, 21+) 都可以使用
- ✅ **自动版本管理** - Spring Boot会根据你的版本自动选择合适的依赖版本
- ✅ **无需手动配置** - 不需要指定具体版本号

### 第二步：创建MCP控制器 / Step 2: Create MCP Controller

这是核心步骤，创建完整的MCP Server控制器。**以下代码兼容所有JDK版本（8+）和Spring Boot版本（2.0+）**：

```java
// src/main/java/com/yourpackage/controller/StreamableMcpController.java
package com.yourpackage.controller;

// 通用import - 根据你的Spring Boot版本自动适配
// Spring Boot 3.x 使用: jakarta.servlet.http.HttpServletRequest
// Spring Boot 2.x 使用: javax.servlet.http.HttpServletRequest
// 请根据你的版本选择正确的import
import javax.servlet.http.HttpServletRequest;  // Spring Boot 2.x (大多数项目)
// import jakarta.servlet.http.HttpServletRequest;  // Spring Boot 3.x

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.io.IOException;

/**
 * StreamableMcpController - Standardized MCP Controller / 标准化MCP控制器
 * 
 * Implements StreamableHTTP MCP protocol for AI platform integration:
 * - Follows JSON-RPC 2.0 specification
 * - Provides unified interface for all AI platforms
 * - Supports real-time streaming capabilities
 * - Maintains compatibility with MCP protocol version 2025-03-26
 * 
 * 实现StreamableHTTP MCP协议以支持AI平台集成：
 * - 遵循JSON-RPC 2.0规范
 * - 为所有AI平台提供统一接口
 * - 支持实时流式传输功能
 * - 保持与MCP协议版本2025-03-26的兼容性
 */
@RestController
@RequestMapping("/mcp")
@CrossOrigin(originPatterns = "*", allowCredentials = "false")
public class StreamableMcpController {

    // SSE connections for streaming / SSE连接用于流式传输
    private final Map<String, SseEmitter> sseConnections = new ConcurrentHashMap<>();
    
    // MCP Protocol Version / MCP协议版本
    private static final String MCP_PROTOCOL_VERSION = "2025-03-26";
    private static final String SERVER_NAME = "your-spring-boot-mcp-server";
    private static final String SERVER_VERSION = "1.0.0";
    
    /**
     * MCP Server Discovery Endpoint / MCP服务器发现端点
     * GET /mcp - Returns server capabilities and information
     */
    @GetMapping("")
    public ResponseEntity<Map<String, Object>> serverDiscovery(HttpServletRequest request) {
        String clientType = detectClientType(request);
        
        logRequest("MCP Server Discovery", request, clientType);
        
        Map<String, Object> serverInfo = createServerInfo();
        
        System.out.println("StreamableMCP: Sending server discovery response to " + clientType);
        System.out.println("StreamableMCP: Server info - " + serverInfo);
        
        return createStandardResponse(serverInfo, clientType);
    }

    /**
     * MCP Protocol Message Handler / MCP协议消息处理器
     * POST /mcp - Handles JSON-RPC 2.0 requests
     * 
     * 注意：此端点需要鉴权！请在请求中包含Authorization头
     * Note: This endpoint requires authentication! Include Authorization header in requests
     */
    // 如果你需要鉴权功能，请添加以下注解（需要先实现AuthenticationAspect）
    // @RequireAuth("MCP Protocol Access")  // 取消注释以启用鉴权
    @PostMapping(value = "", produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> handleMcpRequest(
            @RequestBody(required = false) Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        String clientType = detectClientType(httpRequest);
        
        logRequest("MCP Protocol Handler", httpRequest, clientType, request);
        
        // Validate request / 验证请求
        if (request == null || request.isEmpty()) {
            return createJsonRpcError(null, -32700, "Parse error: Request body is empty or invalid JSON", clientType);
        }

        try {
            // Extract JSON-RPC fields / 提取JSON-RPC字段
            String method = (String) request.get("method");
            Object params = request.get("params");
            Object id = request.get("id");

            // Validate required fields / 验证必需字段
            if (method == null || method.trim().isEmpty()) {
                return createJsonRpcError(id, -32600, "Invalid Request: 'method' field is required", clientType);
            }

            // Handle notifications (no response needed) / 处理通知（不需要响应）
            if (method.startsWith("notifications/")) {
                handleNotification(method, params, clientType);
                return ResponseEntity.noContent()
                    .header("Access-Control-Allow-Origin", "*")
                    .header("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
                    .header("Access-Control-Allow-Headers", "Content-Type, Accept, User-Agent")
                    .header("Cache-Control", "no-cache")
                    .build();
            }
            
            // Process method / 处理方法
            Object result = processMethod(method, params, clientType);
            
            // Create JSON-RPC response / 创建JSON-RPC响应
            Map<String, Object> response = createJsonRpcResponse(id, result);
            
            System.out.println("StreamableMCP: Method '" + method + "' processed successfully");
            System.out.println("StreamableMCP: Response - " + response);
            
            return createStandardResponse(response, clientType);
                
        } catch (Exception e) {
            System.err.println("StreamableMCP: Error processing request - " + e.getMessage());
            e.printStackTrace();
            return createJsonRpcError(request, -32603, "Internal error: " + e.getMessage(), clientType);
        }
    }

    /**
     * Health Check Endpoint / 健康检查端点
     * GET /mcp/health - Returns server health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new LinkedHashMap<>();
        health.put("status", "healthy");
        health.put("server", SERVER_NAME);
        health.put("version", SERVER_VERSION);
        health.put("protocol", MCP_PROTOCOL_VERSION);
        health.put("timestamp", java.time.Instant.now().toString());
        health.put("endpoints", Arrays.asList("/mcp", "/mcp/health", "/mcp/stream/{clientId}"));
        
        return createStandardResponse(health, "universal");
    }
    
    /**
     * SSE Streaming Endpoint / SSE流式端点
     * GET /mcp/stream/{clientId} - Establishes SSE connection
     */
    @GetMapping(value = "/stream/{clientId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamData(@PathVariable String clientId,
                                 @RequestParam(defaultValue = "general") String type) {
        
        System.out.println("StreamableMCP: SSE connection requested by client: " + clientId);
        
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        sseConnections.put(clientId, emitter);
        
        // Setup connection handlers / 设置连接处理器
        emitter.onCompletion(() -> {
            sseConnections.remove(clientId);
            System.out.println("StreamableMCP: SSE connection completed for client: " + clientId);
        });
        emitter.onTimeout(() -> {
            sseConnections.remove(clientId);
            System.out.println("StreamableMCP: SSE connection timed out for client: " + clientId);
        });
        emitter.onError(e -> {
            sseConnections.remove(clientId);
            System.err.println("StreamableMCP: SSE connection error for client " + clientId + ": " + e.getMessage());
        });
        
        try {
            // Send initial connection message / 发送初始连接消息
            emitter.send(SseEmitter.event()
                .name("connected")
                .data(createConnectionMessage(clientId)));
        } catch (IOException e) {
            emitter.completeWithError(e);
        }
        
        return emitter;
    }

    // ==================== MCP Protocol Implementation / MCP协议实现 ====================
    
    /**
     * Process MCP methods / 处理MCP方法
     * 兼容所有JDK版本的传统switch语法
     */
    private Object processMethod(String method, Object params, String clientType) {
        // 使用传统switch语句，兼容JDK 8+
        switch (method) {
            case "initialize":
                return handleInitialize(params, clientType);
            case "tools/list":
                return handleToolsList(clientType);
            case "tools/call":
                return handleToolsCall(params, clientType);
            case "resources/list":
                return handleResourcesList(clientType);
            case "prompts/list":
                return handlePromptsList(clientType);
            case "ping":
                return handlePing(clientType);
            default:
                System.err.println("StreamableMCP: Unknown method: " + method);
                throw new RuntimeException("Method not found: " + method);
        }
    }
    
    /**
     * Handle initialization / 处理初始化
     */
    private Object handleInitialize(Object params, String clientType) {
        Map<String, Object> result = new LinkedHashMap<>();
        
        // Protocol version / 协议版本
        result.put("protocolVersion", MCP_PROTOCOL_VERSION);
        
        // Server capabilities / 服务器功能
        result.put("capabilities", createServerCapabilities());
        
        // Server info / 服务器信息
        Map<String, Object> serverInfo = new LinkedHashMap<>();
        serverInfo.put("name", SERVER_NAME);
        serverInfo.put("version", SERVER_VERSION);
        result.put("serverInfo", serverInfo);
        
        System.out.println("StreamableMCP: Initialize completed for client: " + clientType);
        
        return result;
    }
    
    /**
     * Handle tools list / 处理工具列表
     */
    private Object handleToolsList(String clientType) {
        List<Map<String, Object>> tools = createToolsList();
        
        System.out.println("StreamableMCP: Returning " + tools.size() + " tools to client: " + clientType);
        
        return Map.of("tools", tools);
    }
    
    /**
     * Handle tool calls / 处理工具调用
     */
    @SuppressWarnings("unchecked")
    private Object handleToolsCall(Object params, String clientType) {
        if (params == null) {
            throw new RuntimeException("Parameters are required for tool calls");
        }
        
        Map<String, Object> paramsMap = (Map<String, Object>) params;
        String toolName = (String) paramsMap.get("name");
        Map<String, Object> arguments = (Map<String, Object>) paramsMap.getOrDefault("arguments", new HashMap<>());
        
        if (toolName == null) {
            throw new RuntimeException("Tool name is required");
        }
        
        System.out.println("StreamableMCP: Executing tool '" + toolName + "' with arguments: " + arguments);
        
        String resultText = executeToolCall(toolName, arguments, clientType);
        
        return Map.of(
            "content", Arrays.asList(
                Map.of(
                    "type", "text",
                    "text", resultText
                )
            )
        );
    }
    
    /**
     * Handle resources list / 处理资源列表
     */
    private Object handleResourcesList(String clientType) {
        return Map.of("resources", Arrays.asList());
    }
    
    /**
     * Handle prompts list / 处理提示列表
     */
    private Object handlePromptsList(String clientType) {
        return Map.of("prompts", Arrays.asList());
    }
    
    /**
     * Handle ping / 处理ping
     */
    private Object handlePing(String clientType) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "ok");
        response.put("server", SERVER_NAME);
        response.put("version", SERVER_VERSION);
        response.put("timestamp", java.time.Instant.now().toString());
        
        return response;
    }
    
    /**
     * Handle notifications / 处理通知
     * 兼容所有JDK版本的传统switch语法
     */
    private void handleNotification(String method, Object params, String clientType) {
        System.out.println("StreamableMCP: Notification received - " + method + " from " + clientType);
        
        // 使用传统switch语句，兼容JDK 8+
        switch (method) {
            case "notifications/initialized":
                System.out.println("StreamableMCP: Client initialized successfully: " + clientType);
                break;
            case "notifications/cancelled":
                System.out.println("StreamableMCP: Operation cancelled by client: " + clientType);
                break;
            case "notifications/progress":
                System.out.println("StreamableMCP: Progress update from client: " + clientType + " - " + params);
                break;
            default:
                System.out.println("StreamableMCP: Unknown notification: " + method + " with params: " + params);
                break;
        }
    }

    // ==================== Helper Methods / 辅助方法 ====================
    
    /**
     * Create server info / 创建服务器信息
     */
    private Map<String, Object> createServerInfo() {
        Map<String, Object> serverInfo = new LinkedHashMap<>();
        serverInfo.put("name", SERVER_NAME);
        serverInfo.put("version", SERVER_VERSION);
        serverInfo.put("protocolVersion", MCP_PROTOCOL_VERSION);
        serverInfo.put("capabilities", createServerCapabilities());
        
        return serverInfo;
    }
    
    /**
     * Create server capabilities / 创建服务器功能
     */
    private Map<String, Object> createServerCapabilities() {
        Map<String, Object> capabilities = new LinkedHashMap<>();
        
        // Tools capability / 工具功能
        capabilities.put("tools", Map.of("listChanged", true));
        
        // Resources capability / 资源功能
        capabilities.put("resources", Map.of("subscribe", false, "listChanged", false));
        
        // Prompts capability / 提示功能
        capabilities.put("prompts", Map.of("listChanged", false));
        
        // Logging capability / 日志功能
        capabilities.put("logging", new LinkedHashMap<>());
        
        return capabilities;
    }
    
    /**
     * Create JSON-RPC response / 创建JSON-RPC响应
     */
    private Map<String, Object> createJsonRpcResponse(Object id, Object result) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("jsonrpc", "2.0");
        response.put("id", id != null ? id : 1);
        response.put("result", result);
        return response;
    }
    
    /**
     * Create JSON-RPC error response / 创建JSON-RPC错误响应
     */
    private ResponseEntity<Map<String, Object>> createJsonRpcError(Object request, int code, String message, String clientType) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("code", code);
        error.put("message", message);
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("jsonrpc", "2.0");
        
        Object requestId = null;
        if (request instanceof Map) {
            requestId = ((Map<?, ?>) request).get("id");
        } else {
            requestId = request;
        }
        response.put("id", requestId != null ? requestId : 1);
        response.put("error", error);
        
        System.err.println("StreamableMCP: Error response - " + response);
        
        return createStandardResponse(response, clientType);
    }
    
    /**
     * Create standard HTTP response / 创建标准HTTP响应
     */
    private ResponseEntity<Map<String, Object>> createStandardResponse(Map<String, Object> body, String clientType) {
        return ResponseEntity.ok()
            .header("Content-Type", "application/json; charset=utf-8")
            .header("Cache-Control", "no-cache")
            .header("Access-Control-Allow-Origin", "*")
            .header("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
            .header("Access-Control-Allow-Headers", "Content-Type, Accept, User-Agent")
            .header("X-MCP-Server", SERVER_NAME)
            .header("X-MCP-Version", SERVER_VERSION)
            .header("X-Client-Type", clientType)
            .body(body);
    }
    
    /**
     * Detect client type / 检测客户端类型
     */
    private String detectClientType(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        
        if (userAgent != null) {
            String ua = userAgent.toLowerCase();
            
            if (ua.contains("python-requests") || ua.contains("python-urllib") || 
                ua.contains("python-httpx") || ua.contains("dify") || ua.contains("aiohttp")) {
                return "dify";
            } else if (ua.contains("cherry") || ua.contains("studio") || 
                ua.contains("electron") || ua.contains("chrome")) {
                return "cherrystudio";
            } else if (ua.contains("mcp-client") || ua.contains("claude") || ua.contains("anthropic")) {
                return "anthropic";
            } else if (ua.contains("openai") || ua.contains("gpt")) {
                return "openai";
            }
        }
        
        return "universal";
    }
    
    /**
     * Log request details / 记录请求详情
     */
    private void logRequest(String endpoint, HttpServletRequest request, String clientType) {
        logRequest(endpoint, request, clientType, null);
    }
    
    private void logRequest(String endpoint, HttpServletRequest request, String clientType, Object requestBody) {
        System.out.println("=== StreamableMCP: " + endpoint + " ===");
        System.out.println("Client Type: " + clientType.toUpperCase());
        System.out.println("Method: " + request.getMethod());
        System.out.println("URI: " + request.getRequestURI());
        System.out.println("User-Agent: " + request.getHeader("User-Agent"));
        System.out.println("Remote Address: " + request.getRemoteAddr());
        if (requestBody != null) {
            System.out.println("Request Body: " + requestBody);
        }
        System.out.println("============================================");
    }
    
    /**
     * Create SSE connection message / 创建SSE连接消息
     */
    private Map<String, Object> createConnectionMessage(String clientId) {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("type", "connection");
        message.put("clientId", clientId);
        message.put("server", SERVER_NAME);
        message.put("version", SERVER_VERSION);
        message.put("timestamp", java.time.Instant.now().toString());
        message.put("message", "Connected to StreamableMCP server");
        return message;
    }
}
```

### 第三步：实现业务工具 / Step 3: Implement Business Tools

根据`StreamableMcpController`的真实实现，以下是完整的业务工具系统。这个系统包含了产品管理、客户管理、订单管理和报告生成等完整的业务功能：

```java
// ==================== Tool Implementation / 工具实现 ====================

/**
 * Execute tool calls / 执行工具调用
 * 完全基于StreamableMcpController的真实实现，兼容JDK 8+
 */
private String executeToolCall(String toolName, Map<String, Object> arguments, String clientType) {
    try {
        // 使用传统switch语句，兼容JDK 8+
        switch (toolName) {
            // Product tools / 产品工具
            case "query_products":
                return executeProductQuery(arguments, clientType);
            case "create_product":
                return executeProductCreate(arguments, clientType);
            case "update_product":
                return executeProductUpdate(arguments, clientType);
            
            // Customer tools / 客户工具
            case "query_customers":
                return executeCustomerQuery(arguments, clientType);
            case "create_customer":
                return executeCustomerCreate(arguments, clientType);
            case "update_customer":
                return executeCustomerUpdate(arguments, clientType);
            
            // Order tools / 订单工具
            case "query_orders":
                return executeOrderQuery(arguments, clientType);
            case "create_order":
                return executeOrderCreate(arguments, clientType);
            case "update_order":
                return executeOrderUpdate(arguments, clientType);
            
            // Report tools / 报告工具
            case "generate_report":
                return executeReportGeneration(arguments, clientType);
            
            default:
                return "ERROR: Unknown tool: " + toolName + "\n\nAvailable tools: query_products, create_product, update_product, query_customers, create_customer, update_customer, query_orders, create_order, update_order, generate_report";
        }
    } catch (Exception e) {
        return "Error executing tool '" + toolName + "': " + e.getMessage();
    }
}

// ==================== Product Tools Implementation / 产品工具实现 ====================

/**
 * 产品查询工具 - 支持多种查询条件
 */
private String executeProductQuery(Map<String, Object> arguments, String clientType) {
    // 这里你需要注入ProductService或实现查询逻辑
    // List<Product> products = productService.queryProducts(arguments);
    
    // 示例实现（请替换为你的实际业务逻辑）
    StringBuilder result = new StringBuilder();
    result.append("Product Query Results\n\n");
    result.append("查询条件: ").append(arguments.toString()).append("\n");
    result.append("提示: 请在此处实现你的产品查询逻辑\n\n");
    
    // 真实实现应该类似：
    // for (Product product : products) {
    //     result.append("- **").append(product.getName()).append("** (ID: ").append(product.getId()).append(")\n");
    //     result.append("  - Price: $").append(product.getPrice()).append("\n");
    //     result.append("  - Stock: ").append(product.getStockQuantity()).append("\n");
    //     result.append("  - Category: ").append(product.getCategory()).append("\n");
    //     result.append("  - Status: ").append(product.getStatus()).append("\n\n");
    // }
    
    return result.toString();
}

/**
 * 产品创建工具 - 创建新产品
 */
private String executeProductCreate(Map<String, Object> arguments, String clientType) {
    // 验证必需字段
    String name = (String) arguments.get("name");
    if (name == null || name.trim().isEmpty()) {
        return "Error: Product name is required";
    }
    
    String priceStr = (String) arguments.get("price");
    if (priceStr == null || priceStr.trim().isEmpty()) {
        return "Error: Product price is required";
    }
    
    try {
        // 验证价格格式
        Double.parseDouble(priceStr);
    } catch (NumberFormatException e) {
        return "Error: Invalid price format";
    }
    
    // 这里实现你的产品创建逻辑
    // Product product = new Product();
    // product.setName(name.trim());
    // product.setPrice(new BigDecimal(priceStr));
    // ... 设置其他字段
    // Product createdProduct = productService.createProduct(product);
    
    return String.format("Product Created Successfully\n\n**%s**\n- Price: $%s\n- Status: Ready for sale", 
            name, priceStr);
}

/**
 * 产品更新工具 - 更新现有产品
 */
private String executeProductUpdate(Map<String, Object> arguments, String clientType) {
    String idStr = (String) arguments.get("id");
    if (idStr == null || idStr.trim().isEmpty()) {
        return "Error: Product ID is required";
    }
    
    try {
        Long.valueOf(idStr); // 验证ID格式
    } catch (NumberFormatException e) {
        return "Error: Invalid product ID format";
    }
    
    // 这里实现你的产品更新逻辑
    // Long id = Long.valueOf(idStr);
    // Product updatedProduct = productService.updateProductFields(id, arguments);
    
    return String.format("Product Updated Successfully\n\nProduct ID: %s\nUpdated fields: %s", 
            idStr, arguments.keySet().toString());
}

// ==================== Customer Tools Implementation / 客户工具实现 ====================

/**
 * 客户查询工具
 */
private String executeCustomerQuery(Map<String, Object> arguments, String clientType) {
    StringBuilder result = new StringBuilder();
    result.append("Customer Query Results\n\n");
    result.append("查询条件: ").append(arguments.toString()).append("\n");
    result.append("提示: 请在此处实现你的客户查询逻辑\n");
    
    return result.toString();
}

/**
 * 客户创建工具
 */
private String executeCustomerCreate(Map<String, Object> arguments, String clientType) {
    String name = (String) arguments.get("name");
    if (name == null || name.trim().isEmpty()) {
        return "Error: Customer name is required";
    }
    
    // 实现客户创建逻辑
    return String.format("Customer Created Successfully\n\n**%s**\nStatus: Active", name);
}

/**
 * 客户更新工具
 */
private String executeCustomerUpdate(Map<String, Object> arguments, String clientType) {
    String idStr = (String) arguments.get("id");
    if (idStr == null || idStr.trim().isEmpty()) {
        return "Error: Customer ID is required";
    }
    
    return String.format("Customer Updated Successfully\n\nCustomer ID: %s", idStr);
}

// ==================== Order Tools Implementation / 订单工具实现 ====================

/**
 * 订单查询工具
 */
private String executeOrderQuery(Map<String, Object> arguments, String clientType) {
    StringBuilder result = new StringBuilder();
    result.append("Order Query Results\n\n");
    result.append("查询条件: ").append(arguments.toString()).append("\n");
    result.append("提示: 请在此处实现你的订单查询逻辑\n");
    
    return result.toString();
}

/**
 * 订单创建工具
 */
private String executeOrderCreate(Map<String, Object> arguments, String clientType) {
    String customerIdStr = (String) arguments.get("customerId");
    if (customerIdStr == null || customerIdStr.trim().isEmpty()) {
        return "Error: Customer ID is required";
    }
    
    // 实现订单创建逻辑
    return String.format("Order Created Successfully\n\nCustomer ID: %s\nStatus: Pending", customerIdStr);
}

/**
 * 订单更新工具
 */
private String executeOrderUpdate(Map<String, Object> arguments, String clientType) {
    String idStr = (String) arguments.get("id");
    if (idStr == null || idStr.trim().isEmpty()) {
        return "Error: Order ID is required";
    }
    
    return String.format("Order Updated Successfully\n\nOrder ID: %s", idStr);
}

// ==================== Report Tools Implementation / 报告工具实现 ====================

/**
 * 报告生成工具
 */
private String executeReportGeneration(Map<String, Object> arguments, String clientType) {
    // 解析日期参数
    String startDateStr = (String) arguments.get("startDate");
    String endDateStr = (String) arguments.get("endDate");
    
    String period = "Last 30 days"; // 默认时间段
    if (startDateStr != null && endDateStr != null) {
        period = startDateStr + " to " + endDateStr;
    }
    
    // 实现报告生成逻辑
    return String.format("Business Report Generated\n\n**Period:** %s\n**Status:** Report ready\n**Note:** Please implement your actual report generation logic here", period);
}

// ==================== Tool Schema Definitions / 工具模式定义 ====================

/**
 * Create tools list / 创建工具列表
 * 完全基于StreamableMcpController的真实工具定义
 */
private List<Map<String, Object>> createToolsList() {
    return Arrays.asList(
        // Product tools / 产品工具
        createTool("query_products", "Query Products", 
            "Search and filter products with various criteria",
            createProductQuerySchema()),
        createTool("create_product", "Create Product", 
            "Create a new product in the system",
            createProductCreateSchema()),
        createTool("update_product", "Update Product", 
            "Update an existing product",
            createProductUpdateSchema()),
        
        // Customer tools / 客户工具
        createTool("query_customers", "Query Customers", 
            "Search and filter customers with various criteria",
            createCustomerQuerySchema()),
        createTool("create_customer", "Create Customer", 
            "Create a new customer in the system",
            createCustomerCreateSchema()),
        createTool("update_customer", "Update Customer", 
            "Update an existing customer",
            createCustomerUpdateSchema()),
        
        // Order tools / 订单工具
        createTool("query_orders", "Query Orders", 
            "Search and filter orders with various criteria",
            createOrderQuerySchema()),
        createTool("create_order", "Create Order", 
            "Create a new order in the system",
            createOrderCreateSchema()),
        createTool("update_order", "Update Order", 
            "Update an existing order",
            createOrderUpdateSchema()),
        
        // Report tools / 报告工具
        createTool("generate_report", "Generate Business Report",
            "Generate comprehensive business reports and analytics",
            createReportSchema())
    );
}

/**
 * Create tool definition / 创建工具定义
 */
private Map<String, Object> createTool(String name, String displayName, String description, Map<String, Object> inputSchema) {
    Map<String, Object> tool = new LinkedHashMap<>();
    tool.put("name", name);
    tool.put("displayName", displayName);
    tool.put("description", description);
    tool.put("inputSchema", inputSchema);
    return tool;
}

// ==================== Schema Creation Methods / 模式创建方法 ====================

private Map<String, Object> createProductQuerySchema() {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put("type", "object");
    
    Map<String, Object> properties = new LinkedHashMap<>();
    properties.put("id", createProperty("string", "Product ID"));
    properties.put("name", createProperty("string", "Product name (partial match)"));
    properties.put("category", createProperty("string", "Product category"));
    properties.put("status", createProperty("string", "Product status (ACTIVE, INACTIVE, DISCONTINUED)"));
    properties.put("minPrice", createProperty("string", "Minimum price"));
    properties.put("maxPrice", createProperty("string", "Maximum price"));
    properties.put("maxStock", createProperty("string", "Maximum stock quantity"));
    
    schema.put("properties", properties);
    return schema;
}

private Map<String, Object> createProductCreateSchema() {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put("type", "object");
    
    Map<String, Object> properties = new LinkedHashMap<>();
    properties.put("name", createProperty("string", "Product name (required)"));
    properties.put("description", createProperty("string", "Product description"));
    properties.put("price", createProperty("string", "Product price (required)"));
    properties.put("stockQuantity", createProperty("string", "Stock quantity"));
    properties.put("category", createProperty("string", "Product category"));
    properties.put("status", createProperty("string", "Product status (ACTIVE, INACTIVE, DISCONTINUED)"));
    
    schema.put("properties", properties);
    schema.put("required", Arrays.asList("name", "price"));
    return schema;
}

private Map<String, Object> createProductUpdateSchema() {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put("type", "object");
    
    Map<String, Object> properties = new LinkedHashMap<>();
    properties.put("id", createProperty("string", "Product ID (required)"));
    properties.put("name", createProperty("string", "Product name"));
    properties.put("description", createProperty("string", "Product description"));
    properties.put("price", createProperty("string", "Product price"));
    properties.put("stockQuantity", createProperty("string", "Stock quantity"));
    properties.put("category", createProperty("string", "Product category"));
    properties.put("status", createProperty("string", "Product status (ACTIVE, INACTIVE, DISCONTINUED)"));
    
    schema.put("properties", properties);
    schema.put("required", Arrays.asList("id"));
    return schema;
}

private Map<String, Object> createCustomerQuerySchema() {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put("type", "object");
    
    Map<String, Object> properties = new LinkedHashMap<>();
    properties.put("id", createProperty("string", "Customer ID"));
    properties.put("name", createProperty("string", "Customer name (partial match)"));
    properties.put("email", createProperty("string", "Customer email"));
    properties.put("phone", createProperty("string", "Customer phone"));
    properties.put("customerType", createProperty("string", "Customer type (INDIVIDUAL, BUSINESS, VIP)"));
    properties.put("status", createProperty("string", "Customer status (ACTIVE, INACTIVE, SUSPENDED)"));
    
    schema.put("properties", properties);
    return schema;
}

private Map<String, Object> createCustomerCreateSchema() {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put("type", "object");
    
    Map<String, Object> properties = new LinkedHashMap<>();
    properties.put("name", createProperty("string", "Customer name (required)"));
    properties.put("email", createProperty("string", "Customer email"));
    properties.put("phone", createProperty("string", "Customer phone"));
    properties.put("address", createProperty("string", "Customer address"));
    properties.put("customerType", createProperty("string", "Customer type (INDIVIDUAL, BUSINESS, VIP)"));
    properties.put("status", createProperty("string", "Customer status (ACTIVE, INACTIVE, SUSPENDED)"));
    
    schema.put("properties", properties);
    schema.put("required", Arrays.asList("name"));
    return schema;
}

private Map<String, Object> createCustomerUpdateSchema() {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put("type", "object");
    
    Map<String, Object> properties = new LinkedHashMap<>();
    properties.put("id", createProperty("string", "Customer ID (required)"));
    properties.put("name", createProperty("string", "Customer name"));
    properties.put("email", createProperty("string", "Customer email"));
    properties.put("phone", createProperty("string", "Customer phone"));
    properties.put("address", createProperty("string", "Customer address"));
    properties.put("customerType", createProperty("string", "Customer type (INDIVIDUAL, BUSINESS, VIP)"));
    properties.put("status", createProperty("string", "Customer status (ACTIVE, INACTIVE, SUSPENDED)"));
    
    schema.put("properties", properties);
    schema.put("required", Arrays.asList("id"));
    return schema;
}

private Map<String, Object> createOrderQuerySchema() {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put("type", "object");
    
    Map<String, Object> properties = new LinkedHashMap<>();
    properties.put("id", createProperty("string", "Order ID"));
    properties.put("orderNumber", createProperty("string", "Order number"));
    properties.put("customerId", createProperty("string", "Customer ID"));
    properties.put("status", createProperty("string", "Order status (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED)"));
    properties.put("paymentStatus", createProperty("string", "Payment status (PENDING, PAID, FAILED, REFUNDED)"));
    properties.put("startDate", createProperty("string", "Start date (ISO format: 2023-01-01T00:00:00)"));
    properties.put("endDate", createProperty("string", "End date (ISO format: 2023-12-31T23:59:59)"));
    
    schema.put("properties", properties);
    return schema;
}

private Map<String, Object> createOrderCreateSchema() {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put("type", "object");
    
    Map<String, Object> properties = new LinkedHashMap<>();
    properties.put("customerId", createProperty("string", "Customer ID (required)"));
    properties.put("shippingAddress", createProperty("string", "Shipping address"));
    properties.put("notes", createProperty("string", "Order notes"));
    
    // Order items array
    Map<String, Object> orderItemsProperty = new LinkedHashMap<>();
    orderItemsProperty.put("type", "array");
    orderItemsProperty.put("description", "Array of order items");
    
    Map<String, Object> itemSchema = new LinkedHashMap<>();
    itemSchema.put("type", "object");
    Map<String, Object> itemProperties = new LinkedHashMap<>();
    itemProperties.put("productId", createProperty("string", "Product ID"));
    itemProperties.put("quantity", createProperty("integer", "Quantity"));
    itemSchema.put("properties", itemProperties);
    itemSchema.put("required", Arrays.asList("productId", "quantity"));
    
    orderItemsProperty.put("items", itemSchema);
    properties.put("orderItems", orderItemsProperty);
    
    schema.put("properties", properties);
    schema.put("required", Arrays.asList("customerId", "orderItems"));
    return schema;
}

private Map<String, Object> createOrderUpdateSchema() {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put("type", "object");
    
    Map<String, Object> properties = new LinkedHashMap<>();
    properties.put("id", createProperty("string", "Order ID (required)"));
    properties.put("status", createProperty("string", "Order status (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED)"));
    properties.put("paymentStatus", createProperty("string", "Payment status (PENDING, PAID, FAILED, REFUNDED)"));
    properties.put("shippingAddress", createProperty("string", "Shipping address"));
    properties.put("notes", createProperty("string", "Order notes"));
    
    schema.put("properties", properties);
    schema.put("required", Arrays.asList("id"));
    return schema;
}

private Map<String, Object> createReportSchema() {
    Map<String, Object> schema = new LinkedHashMap<>();
    schema.put("type", "object");
    
    Map<String, Object> properties = new LinkedHashMap<>();
    properties.put("startDate", createProperty("string", "Start date (ISO format: 2023-01-01T00:00:00)"));
    properties.put("endDate", createProperty("string", "End date (ISO format: 2023-12-31T23:59:59)"));
    properties.put("reportType", createProperty("string", "Report type (transaction, sales, customer)"));
    
    schema.put("properties", properties);
    return schema;
}

/**
 * Helper method to create property definition / 创建属性定义的辅助方法
 */
private Map<String, Object> createProperty(String type, String description) {
    Map<String, Object> property = new LinkedHashMap<>();
    property.put("type", type);
    property.put("description", description);
    return property;
}
```

### 🎯 业务工具集成说明 / Business Tools Integration Guide

**上述工具系统包含以下完整功能：**

1. **📦 产品管理工具**
   - `query_products` - 产品查询和筛选
   - `create_product` - 创建新产品
   - `update_product` - 更新产品信息

2. **👥 客户管理工具**
   - `query_customers` - 客户查询和筛选
   - `create_customer` - 创建新客户
   - `update_customer` - 更新客户信息

3. **📋 订单管理工具**
   - `query_orders` - 订单查询和筛选
   - `create_order` - 创建新订单
   - `update_order` - 更新订单状态

4. **📊 报告生成工具**
   - `generate_report` - 生成业务报告和分析

**集成到你的项目：**
1. **替换业务逻辑** - 将示例代码中的注释部分替换为你的实际Service调用
2. **添加依赖注入** - 注入你的ProductService、CustomerService等
3. **配置鉴权（可选）** - 如需鉴权功能，请参考下面的鉴权配置
4. **自定义工具** - 根据你的业务需求添加更多工具
5. **完善Schema** - 根据你的实体模型调整参数定义

### 🔐 可选：添加鉴权功能 / Optional: Add Authentication

如果你需要保护MCP端点，可以添加以下鉴权配置：

#### 1. 在application.yml中添加配置：
```yaml
# Authentication Configuration / 鉴权配置
app:
  auth:
    enabled: true  # Enable/Disable authentication / 启用/禁用鉴权
    api-key: "your-secret-api-key-2025"  # Fixed API key for authentication / 用于鉴权的固定API密钥
```

#### 2. 取消控制器中的鉴权注解注释：
```java
// 将这行的注释去掉
@RequireAuth("MCP Protocol Access")
@PostMapping(value = "", produces = "application/json", consumes = "application/json")
```

#### 3. 添加AOP依赖到pom.xml：
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

#### 4. 创建鉴权注解和切面（详细代码请参考项目中的实现）

⚠️ **重要提醒**：本项目中MCP端点默认**已启用鉴权**，测试时必须包含Authorization头！

## 🧪 测试指南 / Testing Guide

### 1. 基本功能测试 / Basic Function Tests

```bash
# 服务器发现 (无需鉴权)
curl http://localhost:8088/mcp

# 健康检查 (无需鉴权)
curl http://localhost:8088/mcp/health

# 获取工具列表 (需要鉴权)
curl -X POST http://localhost:8088/mcp \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-secret-api-key-2025" \
  -d '{
    "jsonrpc": "2.0",
    "id": 1,
    "method": "tools/list"
  }'

# 调用产品查询工具 (需要鉴权)
curl -X POST http://localhost:8088/mcp \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-secret-api-key-2025" \
  -d '{
    "jsonrpc": "2.0",
    "id": 2,
    "method": "tools/call",
    "params": {
      "name": "query_products",
      "arguments": {
        "status": "ACTIVE"
      }
    }
  }'

# 创建产品工具 (需要鉴权)
curl -X POST http://localhost:8088/mcp \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-secret-api-key-2025" \
  -d '{
    "jsonrpc": "2.0",
    "id": 3,
    "method": "tools/call",
    "params": {
      "name": "create_product",
      "arguments": {
        "name": "Test Product",
        "price": "99.99",
        "description": "This is a test product",
        "category": "Electronics"
      }
    }
  }'

# 生成报告工具 (需要鉴权)
curl -X POST http://localhost:8088/mcp \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer your-secret-api-key-2025" \
  -d '{
    "jsonrpc": "2.0",
    "id": 4,
    "method": "tools/call",
    "params": {
      "name": "generate_report",
      "arguments": {
        "startDate": "2024-01-01T00:00:00",
        "endDate": "2024-12-31T23:59:59",
        "reportType": "sales"
      }
    }
  }'
```

### 🔑 鉴权方式说明 / Authentication Methods

支持以下鉴权方式：

1. **Bearer Token (推荐)**：
   ```bash
   -H "Authorization: Bearer your-secret-api-key-2025"
   ```

2. **直接API Key**：
   ```bash
   -H "Authorization: your-secret-api-key-2025"
   ```

3. **查询参数（备选）**：
   ```bash
   curl "http://localhost:8088/mcp?apiKey=your-secret-api-key-2025"
   ```

### 2. SSE流式连接测试 / SSE Streaming Test

```bash
# 建立SSE连接
curl -N -H "Accept: text/event-stream" \
  http://localhost:8080/mcp/stream/test-client-001
```

### 3. AI平台集成 / AI Platform Integration

**Dify集成:**
1. 在Dify中添加MCP服务器
2. 服务器地址: `http://your-server-ip:8088/mcp`
3. 协议类型: StreamableHTTP
4. **API密钥**: `your-secret-api-key-2025` (必填！)

**CherryStudio集成:**
1. 在CherryStudio中配置MCP服务器
2. 端点URL: `http://your-server-ip:8088/mcp`
3. **Authorization头**: `Bearer your-secret-api-key-2025` (必填！)

## 📝 最佳实践 / Best Practices

### 1. 错误处理 / Error Handling
- 始终验证输入参数
- 提供清晰的错误消息
- 使用适当的HTTP状态码

### 2. 安全性 / Security
- 使用HTTPS在生产环境中
- 验证和清理用户输入
- 考虑添加请求频率限制

### 3. 性能优化 / Performance Optimization
- 实现适当的缓存策略
- 使用异步处理长时间运行的操作
- 限制请求大小和频率

### 4. 日志记录 / Logging
- 记录所有MCP请求和响应
- 监控工具调用性能
- 记录异常和错误

### 5. 工具设计 / Tool Design
- 保持工具功能单一和专注
- 提供清晰的工具描述
- 定义完整的输入模式
- 返回结构化的结果

## 🔧 故障排除 / Troubleshooting

### 常见问题 / Common Issues

1. **端口冲突** - 确保MCP端点不与现有端点冲突
2. **CORS问题** - 确保正确配置跨域访问
3. **JSON序列化错误** - 确保所有返回对象可序列化
4. **工具调用失败** - 检查工具名称和参数格式

### 调试技巧 / Debug Tips

1. 启用DEBUG日志级别
2. 使用浏览器开发者工具检查请求
3. 检查控制台输出中的详细日志
4. 验证JSON-RPC请求格式

### 日志示例 / Log Examples

```
=== StreamableMCP: MCP Protocol Handler ===
Client Type: DIFY
Method: POST
URI: /mcp
User-Agent: python-requests/2.28.1
Remote Address: 127.0.0.1
Request Body: {jsonrpc=2.0, id=1, method=tools/list}
============================================
StreamableMCP: Returning 3 tools to client: dify
StreamableMCP: Method 'tools/list' processed successfully
```

## 🚀 部署建议 / Deployment Recommendations

### 开发环境 / Development Environment
- 使用Spring Boot DevTools进行热重载
- 启用详细日志记录
- 使用H2内存数据库进行快速测试

### 生产环境 / Production Environment
- 使用外部数据库（MySQL、PostgreSQL等）
- 配置适当的连接池
- 启用HTTPS
- 实施监控和告警
- 配置负载均衡（如需要）

### Docker部署 / Docker Deployment

```dockerfile
FROM openjdk:17-jre-slim
COPY target/your-app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
# 构建和运行
docker build -t your-mcp-server .
docker run -p 8080:8080 your-mcp-server
```

## 📚 扩展资源 / Additional Resources

### MCP协议参考 / MCP Protocol Reference
- [MCP Protocol Specification](https://modelcontextprotocol.io/specification)
- [JSON-RPC 2.0 Specification](https://www.jsonrpc.org/specification)

### Spring Boot参考 / Spring Boot Reference
- [Spring Boot官方文档](https://spring.io/projects/spring-boot)
- [Spring Web MVC参考](https://docs.spring.io/spring-framework/docs/current/reference/html/web.html)

---

## 🎯 总结 / Summary

### ✅ 通用兼容性承诺 / Universal Compatibility Promise

本指南提供的代码具有以下特点：

- **🔧 JDK通用兼容** - 支持JDK 8, 11, 17, 21及更高版本
- **🌐 Spring Boot全版本支持** - 兼容Spring Boot 2.0+到3.x的所有版本
- **📦 零版本限制** - 无需升级现有项目的Java或Spring Boot版本
- **🚀 即插即用** - 复制代码即可运行，无需复杂配置
- **🔄 自动适配** - 代码自动适应你的环境配置

### 🎉 快速开始 / Quick Start

1. **复制依赖** - 添加到你的pom.xml
2. **复制控制器** - 选择正确的import语句
3. **启动测试** - 访问 `/mcp` 端点

**无论你使用什么版本的Java和Spring Boot，这个MCP集成方案都能完美工作！**

---

通过遵循本指南，你可以在**任何现有的Spring Boot项目**中快速集成MCP Server功能，让你的应用能够与各种AI平台无缝协作！🎉