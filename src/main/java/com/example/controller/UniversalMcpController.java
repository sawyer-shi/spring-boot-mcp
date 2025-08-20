package com.example.controller;

import com.example.service.ProductService;
import com.example.service.CustomerService;
import com.example.service.OrderService;
import com.example.service.TransactionReportService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.io.IOException;

/**
 * Universal MCP Controller / 通用MCP控制器
 * 
 * Supports StreamableHTTP MCP protocol for all platforms:
 * - Dify (Python-based requests)
 * - CherryStudio (JavaScript-based requests)  
 * - Other MCP-compatible platforms
 * 
 * 支持所有平台的StreamableHTTP MCP协议：
 * - Dify（基于Python的请求）
 * - CherryStudio（基于JavaScript的请求）
 * - 其他MCP兼容平台
 */
@RestController
@RequestMapping("/mcp")
@CrossOrigin(originPatterns = "*", allowCredentials = "false")
public class UniversalMcpController {

    @Autowired
    private ProductService productService;
    
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private TransactionReportService transactionReportService;

    // For SSE connections
    private final Map<String, SseEmitter> sseConnections = new ConcurrentHashMap<>();
    
    /**
     * Helper method to create ResponseEntity with appropriate Content-Type for different clients
     * 为不同客户端创建带有适当Content-Type的ResponseEntity的辅助方法
     */
    private ResponseEntity.BodyBuilder createResponseBuilder(String clientType) {
        ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.ok();
        
        if ("dify".equals(clientType)) {
            // Dify-specific headers - simplified to avoid conflicts
            // Dify专用响应头 - 简化以避免冲突
            responseBuilder
                .header("Content-Type", "application/json")
                .header("Cache-Control", "no-cache");
        } else {
            // Standard headers for other clients
            responseBuilder
                .header("Content-Type", "application/json; charset=utf-8")
                .header("Cache-Control", "no-cache");
        }
        
        return responseBuilder
            .header("Access-Control-Allow-Origin", "*")
            .header("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
            .header("Access-Control-Allow-Headers", "Content-Type, Accept, User-Agent")
            .header("X-MCP-Server", "spring-boot-mcp")
            .header("X-Client-Type", clientType);
    }

    /**
     * MCP Server Discovery (GET request)
     * All platforms use this to discover server capabilities
     * 所有平台使用此端点发现服务器能力
     */
    @GetMapping("")
    public ResponseEntity<Map<String, Object>> serverDiscovery(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        String clientType = detectClientType(userAgent, request);
        
        // Log client connection details / 记录客户端连接详情
        System.out.println("=== MCP Server Discovery ===");
        System.out.println("🔍 Client Type Detected: " + clientType.toUpperCase());
        System.out.println("🔍 User-Agent: " + (userAgent != null ? userAgent : "null"));
        System.out.println("🔍 Remote Address: " + request.getRemoteAddr());
        System.out.println("🔍 Request Method: " + request.getMethod());
        System.out.println("🔍 Request URI: " + request.getRequestURI());
        System.out.println("============================");
        
        Map<String, Object> serverInfo = new HashMap<>();
        serverInfo.put("name", "Spring Boot MCP Server");
        serverInfo.put("version", "1.0.0");
        
        // Use the latest protocol version for better compatibility
        // 使用最新的协议版本以获得更好的兼容性
        if ("dify".equals(clientType)) {
            serverInfo.put("protocolVersion", "2025-03-26"); // Dify's expected version
        } else {
            serverInfo.put("protocolVersion", "2025-03-26"); // Use latest version for all clients
        }
        
        // Universal capabilities that work for all clients
        Map<String, Object> capabilities = new HashMap<>();
        capabilities.put("tools", Map.of("listChanged", true));
        capabilities.put("resources", Map.of("subscribe", false, "listChanged", false));
        capabilities.put("prompts", Map.of("listChanged", false));
        capabilities.put("logging", Map.of());
        
        serverInfo.put("capabilities", capabilities);
        
        // Add client-specific fields if needed
        if ("dify".equals(clientType)) {
            serverInfo.put("protocol", "mcp");
            serverInfo.put("server", Map.of("name", "spring-boot-mcp", "version", "1.0.0"));
            // Dify expects specific MCP server info format
            serverInfo.put("implementation", Map.of(
                "name", "spring-boot-mcp",
                "version", "1.0.0"
            ));
        }
        
        System.out.println("📤 Sending server discovery to " + clientType + ": " + serverInfo);
        
        return createResponseBuilder(clientType).body(serverInfo);
    }

    /**
     * MCP Protocol Handler (POST request)
     * Handles JSON-RPC 2.0 requests from all platforms
     * 处理来自所有平台的JSON-RPC 2.0请求
     */
    @PostMapping(value = "", produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> handleMcpRequest(
            @RequestBody(required = false) Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        String userAgent = httpRequest.getHeader("User-Agent");
        
        // Better client type detection based on request body content
        String clientType = detectClientType(userAgent, httpRequest);
        if (request != null) {
            // Check if request contains Dify client info
            if (request.toString().contains("name=Dify") || request.toString().contains("\"name\":\"Dify\"")) {
                clientType = "dify";
            }
            // Check if request contains CherryStudio client info
            else if (request.toString().contains("Cherry Studio") || request.toString().contains("name=Cherry Studio")) {
                clientType = "cherrystudio";
            }
        }
        
        // Enhanced client connection logging / 增强的客户端连接日志
        System.out.println("=== MCP POST Request ===");
        System.out.println("🎯 CLIENT TYPE: " + clientType.toUpperCase());
        System.out.println("🔍 User-Agent: " + (userAgent != null ? userAgent : "null"));
        System.out.println("🔍 Remote Address: " + httpRequest.getRemoteAddr());
        System.out.println("🔍 Content-Type: " + httpRequest.getHeader("Content-Type"));
        System.out.println("🔍 Accept: " + httpRequest.getHeader("Accept"));
        System.out.println("🔍 Content-Length: " + httpRequest.getHeader("Content-Length"));
        System.out.println("🔍 Request Body: " + request);
        System.out.println("========================");
        
        // Handle empty request - more lenient for Dify
        if (request == null || request.isEmpty()) {
            System.out.println("❌ Empty request body from " + clientType);
            // For Dify, return a more specific error
            if ("dify".equals(clientType)) {
                return createJsonRpcError(1, -32700, "Parse error: Request body is empty or invalid JSON", clientType);
            }
            return createJsonRpcError(null, -32700, "Parse error: Empty request body", clientType);
        }

        try {
            // Extract JSON-RPC fields
            String jsonrpc = (String) request.getOrDefault("jsonrpc", "2.0");
            String method = (String) request.get("method");
            Object params = request.get("params");
            Object id = request.get("id");

            // Validate required fields - more specific for Dify
            if (method == null || method.trim().isEmpty()) {
                System.out.println("❌ Missing or empty method field from " + clientType);
                Object requestId = id != null ? id : 1;
                return createJsonRpcError(requestId, -32600, "Invalid Request: 'method' field is required", clientType);
            }

            // Handle notifications (methods starting with "notifications/")
            if (method.startsWith("notifications/")) {
                System.out.println("📢 Processing notification: " + method + " from client: " + clientType);
                handleNotification(method, params, clientType);
                
                // Different response strategies for different clients
                if ("dify".equals(clientType)) {
                    // For Dify notifications, return 204 No Content (standard JSON-RPC behavior)
                    // Notifications should NOT have any response body according to JSON-RPC 2.0 spec
                    System.out.println("📤 Sending 204 No Content to Dify for notification: " + method);
                    System.out.println("📤 No response body for notification (JSON-RPC 2.0 standard)");
                    
                    ResponseEntity<Void> responseEntity = ResponseEntity.noContent()
                        .header("Access-Control-Allow-Origin", "*")
                        .header("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
                        .header("Access-Control-Allow-Headers", "Content-Type, Accept, User-Agent")
                        .header("Cache-Control", "no-cache")
                        .build();
                    
                    // Log response details for notification
                    System.out.println("📋 Notification Response Details:");
                    System.out.println("   Status Code: " + responseEntity.getStatusCode());
                    System.out.println("   Headers: " + responseEntity.getHeaders());
                    System.out.println("   Body: " + responseEntity.getBody() + " (empty for notifications)");
                    System.out.println("⏳ WAITING: Expecting Dify to send 'tools/list' request next...");
                    System.out.println("========================");
                    
                    return responseEntity;
                } else {
                    // Standard JSON-RPC: notifications should not have responses
                    return ResponseEntity.noContent()
                        .header("Cache-Control", "no-cache")
                        .build();
                }
            }
            
            // Log method calls for debugging
            System.out.println("🔧 Processing method: " + method + " from client: " + clientType);
            System.out.println("🔧 Method parameters: " + params);
            System.out.println("🔧 Request ID: " + id);
            
            // Special attention to tools/list requests
            if ("tools/list".equals(method)) {
                System.out.println("🎯 IMPORTANT: Dify is requesting tools list!");
                System.out.println("🎯 This means MCP handshake was successful!");
            }

            // Handle standard methods
            Object result = handleMethod(method, params, clientType);
            System.out.println("🔧 Method result: " + result);

            // Create JSON-RPC response
            Map<String, Object> response = new LinkedHashMap<>(); // Use LinkedHashMap for consistent ordering
            response.put("jsonrpc", "2.0"); // Always use standard version
            response.put("id", id != null ? id : 1); // Ensure id is never null
            response.put("result", result);
            
            System.out.println("📤 Sending method response to " + clientType + ": " + response);
            
            ResponseEntity<Map<String, Object>> responseEntity = createResponseBuilder(clientType).body(response);
            
            // Log response details
            System.out.println("📋 Response Details:");
            System.out.println("   Status Code: " + responseEntity.getStatusCode());
            System.out.println("   Headers: " + responseEntity.getHeaders());
            System.out.println("   Body: " + responseEntity.getBody());
            
            // Special analysis for tools/list response
            if ("tools/list".equals(method)) {
                System.out.println("🔍 TOOLS LIST ANALYSIS:");
                if (result instanceof Map && ((Map<?, ?>) result).containsKey("tools")) {
                    Object tools = ((Map<?, ?>) result).get("tools");
                    if (tools instanceof List) {
                        System.out.println("   ✅ Tools array found with " + ((List<?>) tools).size() + " tools");
                        for (int i = 0; i < ((List<?>) tools).size(); i++) {
                            Object tool = ((List<?>) tools).get(i);
                            if (tool instanceof Map) {
                                Map<?, ?> toolMap = (Map<?, ?>) tool;
                                System.out.println("   Tool " + (i+1) + ": " + toolMap.get("name") + " (" + toolMap.get("displayName") + ")");
                            }
                        }
                    }
                }
                System.out.println("🎯 Dify should now display these tools in the interface!");
            }
            System.out.println("========================");
            
            return responseEntity;
                
        } catch (Exception e) {
            System.out.println("❌ Exception occurred:");
            System.out.println("   Exception Type: " + e.getClass().getSimpleName());
            System.out.println("   Exception Message: " + e.getMessage());
            System.out.println("   Client Type: " + clientType);
            System.out.println("   Request: " + request);
            e.printStackTrace();
            return createJsonRpcError(request, -32603, "Internal error: " + e.getMessage(), clientType);
        }
    }

    /**
     * Dify Test Endpoint - Simple JSON response for debugging
     * Dify测试端点 - 用于调试的简单JSON响应
     */
    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> testEndpoint() {
        Map<String, Object> testResponse = new LinkedHashMap<>();
        testResponse.put("status", "ok");
        testResponse.put("message", "MCP Server is running");
        testResponse.put("timestamp", System.currentTimeMillis());
        
        return createResponseBuilder("universal").body(testResponse);
    }
    
    /**
     * Debug endpoint to test Dify-specific responses
     * 调试端点测试Dify特定响应
     */
    @PostMapping("/debug")
    public ResponseEntity<Map<String, Object>> debugEndpoint(
            @RequestBody(required = false) Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        String userAgent = httpRequest.getHeader("User-Agent");
        String contentType = httpRequest.getHeader("Content-Type");
        String accept = httpRequest.getHeader("Accept");
        
        Map<String, Object> debugResponse = new LinkedHashMap<>();
        debugResponse.put("jsonrpc", "2.0");
        debugResponse.put("id", 1);
        debugResponse.put("result", Map.of(
            "debug", true,
            "userAgent", userAgent != null ? userAgent : "null",
            "contentType", contentType != null ? contentType : "null",
            "accept", accept != null ? accept : "null",
            "requestBody", request != null ? request.toString() : "null",
            "detectedClient", detectClientType(userAgent, httpRequest),
            "timestamp", System.currentTimeMillis()
        ));
        
        System.out.println("🐛 Debug request from: " + userAgent);
        System.out.println("🐛 Response: " + debugResponse);
        
        return createResponseBuilder(detectClientType(userAgent, httpRequest)).body(debugResponse);
    }

    /**
     * SSE Endpoint for real-time streaming (optional)
     * SSE端点用于实时流传输（可选）
     */
    @GetMapping(value = "/stream/{clientId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamData(@PathVariable String clientId,
                                 @RequestParam(defaultValue = "general") String type) {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        sseConnections.put(clientId, emitter);
        
        emitter.onCompletion(() -> sseConnections.remove(clientId));
        emitter.onTimeout(() -> sseConnections.remove(clientId));
        emitter.onError(e -> sseConnections.remove(clientId));
        
        try {
            // Send initial connection message
            emitter.send(SseEmitter.event()
                .name("connected")
                .data("Connected to MCP server"));
        } catch (IOException e) {
            emitter.completeWithError(e);
        }
        
        return emitter;
    }

    /**
     * Detect client type based on request characteristics
     * 根据请求特征检测客户端类型
     */
    private String detectClientType(String userAgent, HttpServletRequest request) {
        String detectedType = "universal"; // Default
        String detectionReason = "default fallback";
        
        if (userAgent != null) {
            String ua = userAgent.toLowerCase();
            
            // Dify uses Python-based HTTP clients
            if (ua.contains("python-requests") || ua.contains("python-urllib") || 
                ua.contains("python-httpx") || ua.contains("dify") || ua.contains("aiohttp")) {
                detectedType = "dify";
                detectionReason = "Python HTTP client detected in User-Agent: " + userAgent;
            }
            // CherryStudio uses browser-based requests or Node.js
            else if (ua.contains("cherry") || ua.contains("studio") || 
                ua.contains("electron") || ua.contains("chrome")) {
                detectedType = "cherrystudio";
                detectionReason = "Browser/Electron client detected in User-Agent: " + userAgent;
            }
            // Other common MCP clients
            else if (ua.contains("mcp-client") || ua.contains("claude") || ua.contains("anthropic")) {
                detectedType = "anthropic";
                detectionReason = "Anthropic client detected in User-Agent: " + userAgent;
            }
            else if (ua.contains("openai") || ua.contains("gpt")) {
                detectedType = "openai";
                detectionReason = "OpenAI client detected in User-Agent: " + userAgent;
            }
            else if (ua.contains("node")) {
                detectedType = "sse-client";
                detectionReason = "Node.js client detected in User-Agent: " + userAgent;
            }
        }
        
        // Check request body for client info to better detect Dify
        String requestBody = request.getAttribute("requestBody") != null ? 
            request.getAttribute("requestBody").toString() : "";
        if (requestBody.contains("\"name\":\"Dify\"") || requestBody.contains("name=Dify")) {
            if (!"dify".equals(detectedType)) {
                detectedType = "dify";
                detectionReason = "Dify client info found in request body";
            }
        }
        
        // Check for other indicators
        String accept = request.getHeader("Accept");
        String contentType = request.getHeader("Content-Type");
        
        if (accept != null && accept.contains("text/event-stream")) {
            if ("universal".equals(detectedType)) {
                detectedType = "sse-client";
                detectionReason = "SSE support detected in Accept header: " + accept;
            }
        }
        
        // Log detection details for debugging / 记录检测详情用于调试
        System.out.println("🕵️ Client Type Detection Result:");
        System.out.println("   ➤ Detected Type: " + detectedType.toUpperCase());
        System.out.println("   ➤ Detection Reason: " + detectionReason);
        System.out.println("   ➤ Remote Address: " + request.getRemoteAddr());
        
        return detectedType;
    }

    /**
     * Handle different MCP methods
     * 处理不同的MCP方法
     */
    private Object handleMethod(String method, Object params, String clientType) {
        return switch (method) {
            case "initialize" -> handleInitialize(params, clientType);
            case "tools/list" -> handleToolsList(clientType);
            case "tools/call" -> handleToolsCall(params, clientType);
            case "resources/list" -> handleResourcesList(clientType);
            case "prompts/list" -> handlePromptsList(clientType);
            default -> throw new RuntimeException("Method not found: " + method);
        };
    }

    /**
     * Handle notifications (no response needed)
     * 处理通知（不需要响应）
     */
    private void handleNotification(String method, Object params, String clientType) {
        System.out.println("Handling notification: " + method + " from client: " + clientType);
        
        switch (method) {
            case "notifications/initialized" -> {
                // Client has completed initialization
                System.out.println("✅ Client initialized successfully: " + clientType);
            }
            case "notifications/cancelled" -> {
                // Operation was cancelled
                System.out.println("⚠️ Operation cancelled by client: " + clientType);
            }
            case "notifications/progress" -> {
                // Progress update
                System.out.println("📈 Progress update from client: " + clientType + " - " + params);
            }
            default -> {
                System.out.println("❓ Unknown notification: " + method + " from " + clientType + " with params: " + params);
            }
        }
    }

    private Object handleInitialize(Object params, String clientType) {
        // Use LinkedHashMap for consistent field ordering
        Map<String, Object> result = new LinkedHashMap<>();
        
        // Match client's protocol version for better compatibility
        String protocolVersion = "2024-11-05"; // Default
        if (params instanceof Map) {
            Map<String, Object> paramsMap = (Map<String, Object>) params;
            String clientVersion = (String) paramsMap.get("protocolVersion");
            if ("2025-03-26".equals(clientVersion)) {
                protocolVersion = "2025-03-26"; // Match Dify's expected version
            }
        }
        
        // MCP 2025-03-26 specification order: protocolVersion first
        result.put("protocolVersion", protocolVersion);
        
        // Server capabilities - exactly as per MCP spec
        Map<String, Object> capabilities = new LinkedHashMap<>();
        
        // Tools capability
        Map<String, Object> toolsCapability = new LinkedHashMap<>();
        toolsCapability.put("listChanged", true);
        capabilities.put("tools", toolsCapability);
        
        // Resources capability
        Map<String, Object> resourcesCapability = new LinkedHashMap<>();
        resourcesCapability.put("subscribe", false);
        resourcesCapability.put("listChanged", false);
        capabilities.put("resources", resourcesCapability);
        
        // Prompts capability
        Map<String, Object> promptsCapability = new LinkedHashMap<>();
        promptsCapability.put("listChanged", false);
        capabilities.put("prompts", promptsCapability);
        
        // Logging capability - empty object
        capabilities.put("logging", new LinkedHashMap<>());
        
        result.put("capabilities", capabilities);
        
        // Server info
        Map<String, Object> serverInfo = new LinkedHashMap<>();
        serverInfo.put("name", "spring-boot-mcp");
        serverInfo.put("version", "1.0.0");
        result.put("serverInfo", serverInfo);
        
        System.out.println("🔧 Initialize response for " + clientType + " with protocol version: " + protocolVersion);
        
        return result;
    }

    private Object handleToolsList(String clientType) {
        List<Map<String, Object>> tools = Arrays.asList(
            createTool("get_products", "Get Products", 
                "Retrieve all products or search products by criteria. Supports filtering and pagination.",
                createToolSchema("get_products")),
            
            createTool("get_customers", "Get Customers",
                "Retrieve all customers or search customers by criteria. Supports filtering and pagination.", 
                createToolSchema("get_customers")),
            
            createTool("get_orders", "Get Orders",
                "Retrieve all orders or search orders by criteria. Supports filtering by customer, status, and date range.",
                createToolSchema("get_orders")),
            
            createTool("generate_report", "Generate Business Report",
                "Generate comprehensive business reports including transactions, sales analysis, and statistics.",
                createToolSchema("generate_report"))
        );
        
        return Map.of("tools", tools);
    }

    private Object handleToolsCall(Object params, String clientType) {
        if (params == null) {
            return createToolError("Parameters are required for tool calls", clientType);
        }
        
        Map<String, Object> paramsMap = (Map<String, Object>) params;
        String name = (String) paramsMap.get("name");
        Map<String, Object> arguments = (Map<String, Object>) paramsMap.getOrDefault("arguments", new HashMap<>());
        
        if (name == null) {
            return createToolError("Tool name is required", clientType);
        }
        
        try {
            String resultText = switch (name) {
                case "get_products" -> handleProductsCall(arguments, clientType);
                case "get_customers" -> handleCustomersCall(arguments, clientType);
                case "get_orders" -> handleOrdersCall(arguments, clientType);
                case "generate_report" -> handleReportCall(arguments, clientType);
                default -> "❌ Unknown tool: " + name + "\n\nAvailable tools: get_products, get_customers, get_orders, generate_report";
            };
            
            return Map.of(
                "content", Arrays.asList(
                    Map.of(
                        "type", "text",
                        "text", resultText
                    )
                )
            );
        } catch (Exception e) {
            return createToolError("Error executing tool '" + name + "': " + e.getMessage(), clientType);
        }
    }

    private Object handleResourcesList(String clientType) {
        // Return empty resources list - can be extended later
        return Map.of("resources", Arrays.asList());
    }

    private Object handlePromptsList(String clientType) {
        // Return empty prompts list - can be extended later
        return Map.of("prompts", Arrays.asList());
    }

    // Tool execution methods
    private String handleProductsCall(Map<String, Object> arguments, String clientType) {
        var products = productService.getAllProducts();
        
        if ("dify".equals(clientType)) {
            return "📦 **Products** (" + products.size() + " items)\n\n" + 
                   products.stream()
                           .limit(8)
                           .map(p -> "🔹 **" + p.toString() + "**")
                           .reduce("", (a, b) -> a + b + "\n");
        } else {
            return "Products (" + products.size() + " items):\n\n" + 
                   products.stream()
                           .limit(10)
                           .map(p -> "• " + p.toString())
                           .reduce("", (a, b) -> a + b + "\n");
        }
    }

    private String handleCustomersCall(Map<String, Object> arguments, String clientType) {
        var customers = customerService.getAllCustomers();
        
        if ("dify".equals(clientType)) {
            return "👥 **Customers** (" + customers.size() + " items)\n\n" + 
                   customers.stream()
                            .limit(8)
                            .map(c -> "🔹 **" + c.toString() + "**")
                            .reduce("", (a, b) -> a + b + "\n");
        } else {
            return "Customers (" + customers.size() + " items):\n\n" + 
                   customers.stream()
                            .limit(10)
                            .map(c -> "• " + c.toString())
                            .reduce("", (a, b) -> a + b + "\n");
        }
    }

    private String handleOrdersCall(Map<String, Object> arguments, String clientType) {
        var orders = orderService.getAllOrders();
        
        if ("dify".equals(clientType)) {
            return "📋 **Orders** (" + orders.size() + " items)\n\n" + 
                   orders.stream()
                         .limit(8)
                         .map(o -> "🔹 **" + o.toString() + "**")
                         .reduce("", (a, b) -> a + b + "\n");
        } else {
            return "Orders (" + orders.size() + " items):\n\n" + 
                   orders.stream()
                         .limit(10)
                         .map(o -> "• " + o.toString())
                         .reduce("", (a, b) -> a + b + "\n");
        }
    }

    private String handleReportCall(Map<String, Object> arguments, String clientType) {
        java.time.LocalDateTime startDate = java.time.LocalDateTime.now().minusDays(30);
        java.time.LocalDateTime endDate = java.time.LocalDateTime.now();
        var reports = transactionReportService.getTransactionReport(startDate, endDate);
        
        if ("dify".equals(clientType)) {
            return "📊 **Transaction Report** (Last 30 days)\n\n" +
                   "📈 **Total transactions:** " + reports.size() + "\n" +
                   "📅 **Period:** " + startDate.toLocalDate() + " to " + endDate.toLocalDate() + "\n\n" +
                   "💡 **Status:** " + (reports.isEmpty() ? "No transactions found" : "Data successfully retrieved");
        } else {
            return "Transaction Report (Last 30 days):\n\n" +
                   "Total transactions: " + reports.size() + "\n" +
                   "Period: " + startDate.toLocalDate() + " to " + endDate.toLocalDate();
        }
    }

    // Helper methods
    private Map<String, Object> createTool(String name, String displayName, String description, Map<String, Object> inputSchema) {
        Map<String, Object> tool = new HashMap<>();
        tool.put("name", name);
        tool.put("displayName", displayName);
        tool.put("description", description);
        tool.put("inputSchema", inputSchema);
        return tool;
    }

    private Map<String, Object> createToolSchema(String toolName) {
        // Simple schema - can be extended with specific parameters for each tool
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");
        schema.put("properties", Map.of(
            "action", Map.of(
                "type", "string",
                "description", "Action to perform (e.g., 'all', 'search', 'filter')",
                "default", "all"
            ),
            "query", Map.of(
                "type", "string", 
                "description", "Search query or filter criteria"
            ),
            "limit", Map.of(
                "type", "integer",
                "description", "Maximum number of results to return",
                "default", 10
            )
        ));
        return schema;
    }

    private Map<String, Object> createToolError(String message, String clientType) {
        String errorMessage = ("dify".equals(clientType) ? "❌ " : "Error: ") + message;
        
        return Map.of(
            "content", Arrays.asList(
                Map.of(
                    "type", "text",
                    "text", errorMessage
                )
            ),
            "isError", true
        );
    }

    private ResponseEntity<Map<String, Object>> createJsonRpcError(Map<String, Object> request, int code, String message, String clientType) {
        Map<String, Object> error = new HashMap<>();
        error.put("code", code);
        error.put("message", message);
        
        Map<String, Object> response = new LinkedHashMap<>(); // Use LinkedHashMap for consistent ordering
        response.put("jsonrpc", "2.0");
        Object requestId = request != null ? request.get("id") : null;
        response.put("id", requestId != null ? requestId : 1); // Ensure id is never null
        response.put("error", error);
        
        System.out.println("📤 Sending error response to " + clientType + ": " + response);
        
        return createResponseBuilder(clientType).body(response);
    }
    
    // Overloaded method for direct ID specification
    private ResponseEntity<Map<String, Object>> createJsonRpcError(Object requestId, int code, String message, String clientType) {
        Map<String, Object> error = new HashMap<>();
        error.put("code", code);
        error.put("message", message);
        
        Map<String, Object> response = new LinkedHashMap<>(); // Use LinkedHashMap for consistent ordering
        response.put("jsonrpc", "2.0");
        response.put("id", requestId != null ? requestId : 1); // Ensure id is never null
        response.put("error", error);
        
        System.out.println("📤 Sending error response to " + clientType + ": " + response);
        
        return createResponseBuilder(clientType).body(response);
    }
}
