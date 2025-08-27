package com.example.controller;

import com.example.annotation.RequireAuth;
import com.example.service.ProductService;
import com.example.service.CustomerService;
import com.example.service.OrderService;
import com.example.service.TransactionReportService;
import com.example.entity.Customer;
import com.example.entity.Order;
import com.example.entity.OrderItem;
import com.example.entity.Product;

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

    @Autowired
    private ProductService productService;
    
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private TransactionReportService transactionReportService;

    // SSE connections for streaming / SSE连接用于流式传输
    private final Map<String, SseEmitter> sseConnections = new ConcurrentHashMap<>();
    
    // MCP Protocol Version / MCP协议版本
    private static final String MCP_PROTOCOL_VERSION = "2025-03-26";
    private static final String SERVER_NAME = "spring-boot-mcp-streamable";
    private static final String SERVER_VERSION = "1.0.0";
    
    /**
     * MCP Server Discovery Endpoint / MCP服务器发现端点
     * GET /mcp - Returns server capabilities and information
     * GET /mcp - 返回服务器功能和信息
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
     * POST /mcp - 处理JSON-RPC 2.0请求
     * 
     * @RequireAuth Applied for secure access to MCP protocol endpoints
     * @RequireAuth 应用于MCP协议端点的安全访问
     */
    @RequireAuth("MCP Protocol Access")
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
     * GET /mcp/health - 返回服务器健康状态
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
     * GET /mcp/stream/{clientId} - 建立SSE连接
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
     */
    private Object processMethod(String method, Object params, String clientType) {
        return switch (method) {
            case "initialize" -> handleInitialize(params, clientType);
            case "tools/list" -> handleToolsList(clientType);
            case "tools/call" -> handleToolsCall(params, clientType);
            case "resources/list" -> handleResourcesList(clientType);
            case "prompts/list" -> handlePromptsList(clientType);
            case "ping" -> handlePing(clientType);
            default -> {
                System.err.println("StreamableMCP: Unknown method: " + method);
                throw new RuntimeException("Method not found: " + method);
            }
        };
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
     */
    private void handleNotification(String method, Object params, String clientType) {
        System.out.println("StreamableMCP: Notification received - " + method + " from " + clientType);
        
        switch (method) {
            case "notifications/initialized" -> 
                System.out.println("StreamableMCP: Client initialized successfully: " + clientType);
            case "notifications/cancelled" -> 
                System.out.println("StreamableMCP: Operation cancelled by client: " + clientType);
            case "notifications/progress" -> 
                System.out.println("StreamableMCP: Progress update from client: " + clientType + " - " + params);
            default -> 
                System.out.println("StreamableMCP: Unknown notification: " + method + " with params: " + params);
        }
    }

    // ==================== Tool Implementation / 工具实现 ====================
    
    /**
     * Execute tool calls / 执行工具调用
     */
    private String executeToolCall(String toolName, Map<String, Object> arguments, String clientType) {
        try {
            return switch (toolName) {
                // Product tools / 产品工具
                case "query_products" -> executeProductQuery(arguments, clientType);
                case "create_product" -> executeProductCreate(arguments, clientType);
                case "update_product" -> executeProductUpdate(arguments, clientType);
                
                // Customer tools / 客户工具
                case "query_customers" -> executeCustomerQuery(arguments, clientType);
                case "create_customer" -> executeCustomerCreate(arguments, clientType);
                case "update_customer" -> executeCustomerUpdate(arguments, clientType);
                
                // Order tools / 订单工具
                case "query_orders" -> executeOrderQuery(arguments, clientType);
                case "create_order" -> executeOrderCreate(arguments, clientType);
                case "update_order" -> executeOrderUpdate(arguments, clientType);
                
                // Report tools / 报告工具
                case "generate_report" -> executeReportGeneration(arguments, clientType);
                
                default -> "ERROR: Unknown tool: " + toolName + "\n\nAvailable tools: query_products, create_product, update_product, query_customers, create_customer, update_customer, query_orders, create_order, update_order, generate_report";
            };
        } catch (Exception e) {
            return "Error executing tool '" + toolName + "': " + e.getMessage();
        }
    }
    
    // Product tool implementations / 产品工具实现
    private String executeProductQuery(Map<String, Object> arguments, String clientType) {
        var products = productService.queryProducts(arguments);
        
        StringBuilder result = new StringBuilder();
        result.append("Product Query Results (").append(products.size()).append(" items)\n\n");
        
        for (Product product : products) {
            result.append("- **").append(product.getName()).append("** (ID: ").append(product.getId()).append(")\n");
            result.append("  - Price: $").append(product.getPrice()).append("\n");
            result.append("  - Stock: ").append(product.getStockQuantity()).append("\n");
            result.append("  - Category: ").append(product.getCategory() != null ? product.getCategory() : "N/A").append("\n");
            result.append("  - Status: ").append(product.getStatus()).append("\n\n");
        }
        
        return result.toString();
    }
    
    private String executeProductCreate(Map<String, Object> arguments, String clientType) {
        Product product = new Product();
        
        // Validate required fields / 验证必需字段
        String name = (String) arguments.get("name");
        if (name == null || name.trim().isEmpty()) {
            return "Error: Product name is required";
        }
        product.setName(name.trim());
        
        String priceStr = (String) arguments.get("price");
        if (priceStr == null || priceStr.trim().isEmpty()) {
            return "Error: Product price is required";
        }
        
        try {
            product.setPrice(new java.math.BigDecimal(priceStr));
        } catch (NumberFormatException e) {
            return "Error: Invalid price format";
        }
        
        // Set optional fields / 设置可选字段
        if (arguments.get("description") != null) {
            product.setDescription((String) arguments.get("description"));
        }
        if (arguments.get("category") != null) {
            product.setCategory((String) arguments.get("category"));
        }
        if (arguments.get("stockQuantity") != null) {
            try {
                product.setStockQuantity(Integer.valueOf((String) arguments.get("stockQuantity")));
            } catch (NumberFormatException e) {
                return "Error: Invalid stock quantity format";
            }
        }
        if (arguments.get("status") != null) {
            try {
                product.setStatus(Product.ProductStatus.valueOf(((String) arguments.get("status")).toUpperCase()));
            } catch (IllegalArgumentException e) {
                return "Error: Invalid status. Valid values: ACTIVE, INACTIVE, DISCONTINUED";
            }
        }
        
        Product createdProduct = productService.createProduct(product);
        
        return String.format("Product Created Successfully\n\n**%s** (ID: %d)\n- Price: $%.2f\n- Stock: %d\n- Category: %s\n- Status: %s", 
                createdProduct.getName(), 
                createdProduct.getId(),
                createdProduct.getPrice(),
                createdProduct.getStockQuantity(),
                createdProduct.getCategory() != null ? createdProduct.getCategory() : "N/A",
                createdProduct.getStatus());
    }
    
    private String executeProductUpdate(Map<String, Object> arguments, String clientType) {
        String idStr = (String) arguments.get("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            return "Error: Product ID is required";
        }
        
        try {
            Long id = Long.valueOf(idStr);
            Product updatedProduct = productService.updateProductFields(id, arguments);
            
            return String.format("Product Updated Successfully\n\n**%s** (ID: %d)\n- Price: $%.2f\n- Stock: %d\n- Category: %s\n- Status: %s", 
                    updatedProduct.getName(), 
                    updatedProduct.getId(),
                    updatedProduct.getPrice(),
                    updatedProduct.getStockQuantity(),
                    updatedProduct.getCategory() != null ? updatedProduct.getCategory() : "N/A",
                    updatedProduct.getStatus());
        } catch (NumberFormatException e) {
            return "Error: Invalid product ID format";
        } catch (Exception e) {
            return "Error updating product: " + e.getMessage();
        }
    }
    
    // Customer tool implementations / 客户工具实现
    private String executeCustomerQuery(Map<String, Object> arguments, String clientType) {
        var customers = customerService.queryCustomers(arguments);
        
        StringBuilder result = new StringBuilder();
        result.append("Customer Query Results (").append(customers.size()).append(" items)\n\n");
        
        for (Customer customer : customers) {
            result.append("- **").append(customer.getName()).append("** (ID: ").append(customer.getId()).append(")\n");
            result.append("  - Email: ").append(customer.getEmail() != null ? customer.getEmail() : "N/A").append("\n");
            result.append("  - Phone: ").append(customer.getPhone() != null ? customer.getPhone() : "N/A").append("\n");
            result.append("  - Type: ").append(customer.getCustomerType()).append("\n");
            result.append("  - Status: ").append(customer.getStatus()).append("\n\n");
        }
        
        return result.toString();
    }
    
    private String executeCustomerCreate(Map<String, Object> arguments, String clientType) {
        Customer customer = new Customer();
        
        // Validate required fields / 验证必需字段
        String name = (String) arguments.get("name");
        if (name == null || name.trim().isEmpty()) {
            return "Error: Customer name is required";
        }
        customer.setName(name.trim());
        
        // Set optional fields / 设置可选字段
        if (arguments.get("email") != null) {
            customer.setEmail((String) arguments.get("email"));
        }
        if (arguments.get("phone") != null) {
            customer.setPhone((String) arguments.get("phone"));
        }
        if (arguments.get("address") != null) {
            customer.setAddress((String) arguments.get("address"));
        }
        if (arguments.get("customerType") != null) {
            try {
                customer.setCustomerType(Customer.CustomerType.valueOf(((String) arguments.get("customerType")).toUpperCase()));
            } catch (IllegalArgumentException e) {
                return "Error: Invalid customer type. Valid values: INDIVIDUAL, BUSINESS, VIP";
            }
        }
        if (arguments.get("status") != null) {
            try {
                customer.setStatus(Customer.CustomerStatus.valueOf(((String) arguments.get("status")).toUpperCase()));
            } catch (IllegalArgumentException e) {
                return "Error: Invalid status. Valid values: ACTIVE, INACTIVE, SUSPENDED";
            }
        }
        
        Customer createdCustomer = customerService.createCustomer(customer);
        
        return String.format("Customer Created Successfully\n\n**%s** (ID: %d)\n- Email: %s\n- Phone: %s\n- Type: %s\n- Status: %s", 
                createdCustomer.getName(), 
                createdCustomer.getId(),
                createdCustomer.getEmail() != null ? createdCustomer.getEmail() : "N/A",
                createdCustomer.getPhone() != null ? createdCustomer.getPhone() : "N/A",
                createdCustomer.getCustomerType(),
                createdCustomer.getStatus());
    }
    
    private String executeCustomerUpdate(Map<String, Object> arguments, String clientType) {
        String idStr = (String) arguments.get("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            return "Error: Customer ID is required";
        }
        
        try {
            Long id = Long.valueOf(idStr);
            Customer updatedCustomer = customerService.updateCustomerFields(id, arguments);
            
            return String.format("Customer Updated Successfully\n\n**%s** (ID: %d)\n- Email: %s\n- Phone: %s\n- Type: %s\n- Status: %s", 
                    updatedCustomer.getName(), 
                    updatedCustomer.getId(),
                    updatedCustomer.getEmail() != null ? updatedCustomer.getEmail() : "N/A",
                    updatedCustomer.getPhone() != null ? updatedCustomer.getPhone() : "N/A",
                    updatedCustomer.getCustomerType(),
                    updatedCustomer.getStatus());
        } catch (NumberFormatException e) {
            return "Error: Invalid customer ID format";
        } catch (Exception e) {
            return "Error updating customer: " + e.getMessage();
        }
    }
    
    // Order tool implementations / 订单工具实现
    private String executeOrderQuery(Map<String, Object> arguments, String clientType) {
        var orders = orderService.queryOrders(arguments);
        
        StringBuilder result = new StringBuilder();
        result.append("Order Query Results (").append(orders.size()).append(" items)\n\n");
        
        for (Order order : orders) {
            result.append("- **Order ").append(order.getOrderNumber()).append("** (ID: ").append(order.getId()).append(")\n");
            result.append("  - Customer: ").append(order.getCustomer().getName()).append("\n");
            result.append("  - Total: $").append(order.getTotalAmount()).append("\n");
            result.append("  - Status: ").append(order.getStatus()).append("\n");
            result.append("  - Payment: ").append(order.getPaymentStatus()).append("\n");
            result.append("  - Date: ").append(order.getOrderDate().toString()).append("\n\n");
        }
        
        return result.toString();
    }
    
    private String executeOrderCreate(Map<String, Object> arguments, String clientType) {
        Order order = new Order();
        
        // Validate required fields / 验证必需字段
        String customerIdStr = (String) arguments.get("customerId");
        if (customerIdStr == null || customerIdStr.trim().isEmpty()) {
            return "Error: Customer ID is required";
        }
        
        try {
            Long customerId = Long.valueOf(customerIdStr);
            Customer customer = customerService.getCustomerById(customerId)
                    .orElseThrow(() -> new RuntimeException("Customer not found with id: " + customerId));
            order.setCustomer(customer);
            
            // Set optional fields / 设置可选字段
            if (arguments.get("shippingAddress") != null) {
                order.setShippingAddress((String) arguments.get("shippingAddress"));
            }
            if (arguments.get("notes") != null) {
                order.setNotes((String) arguments.get("notes"));
            }
            
            // Handle order items / 处理订单项目
            Object orderItemsObj = arguments.get("orderItems");
            if (orderItemsObj != null && orderItemsObj instanceof List) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> orderItemsList = (List<Map<String, Object>>) orderItemsObj;
                
                for (Map<String, Object> itemMap : orderItemsList) {
                    String productIdStr = (String) itemMap.get("productId");
                    Object quantityObj = itemMap.get("quantity");
                    
                    if (productIdStr == null || quantityObj == null) {
                        return "Error: Each order item must have productId and quantity";
                    }
                    
                    Long productId = Long.valueOf(productIdStr);
                    Integer quantity = null;
                    
                    if (quantityObj instanceof String) {
                        quantity = Integer.valueOf((String) quantityObj);
                    } else if (quantityObj instanceof Integer) {
                        quantity = (Integer) quantityObj;
                    } else {
                        return "Error: Invalid quantity format";
                    }
                    
                    Product product = productService.getProductById(productId)
                            .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));
                    
                    OrderItem orderItem = new OrderItem();
                    orderItem.setProduct(product);
                    orderItem.setQuantity(quantity);
                    orderItem.setUnitPrice(product.getPrice());
                    order.addOrderItem(orderItem);
                }
            }
            
            Order createdOrder = orderService.createOrder(order);
            
            return String.format("Order Created Successfully\n\n**Order %s** (ID: %d)\n- Customer: %s\n- Total: $%.2f\n- Status: %s\n- Payment: %s\n- Items: %d", 
                    createdOrder.getOrderNumber(), 
                    createdOrder.getId(),
                    createdOrder.getCustomer().getName(),
                    createdOrder.getTotalAmount(),
                    createdOrder.getStatus(),
                    createdOrder.getPaymentStatus(),
                    createdOrder.getOrderItems().size());
                    
        } catch (NumberFormatException e) {
            return "Error: Invalid ID format";
        } catch (Exception e) {
            return "Error creating order: " + e.getMessage();
        }
    }
    
    private String executeOrderUpdate(Map<String, Object> arguments, String clientType) {
        String idStr = (String) arguments.get("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            return "Error: Order ID is required";
        }
        
        try {
            Long id = Long.valueOf(idStr);
            Order updatedOrder = orderService.updateOrderFields(id, arguments);
            
            return String.format("Order Updated Successfully\n\n**Order %s** (ID: %d)\n- Customer: %s\n- Total: $%.2f\n- Status: %s\n- Payment: %s\n- Date: %s", 
                    updatedOrder.getOrderNumber(), 
                    updatedOrder.getId(),
                    updatedOrder.getCustomer().getName(),
                    updatedOrder.getTotalAmount(),
                    updatedOrder.getStatus(),
                    updatedOrder.getPaymentStatus(),
                    updatedOrder.getOrderDate().toString());
        } catch (NumberFormatException e) {
            return "Error: Invalid order ID format";
        } catch (Exception e) {
            return "Error updating order: " + e.getMessage();
        }
    }
    
    // Report tool implementation / 报告工具实现
    private String executeReportGeneration(Map<String, Object> arguments, String clientType) {
        java.time.LocalDateTime startDate = java.time.LocalDateTime.now().minusDays(30);
        java.time.LocalDateTime endDate = java.time.LocalDateTime.now();
        
        // Parse date parameters if provided / 解析日期参数（如果提供）
        if (arguments.get("startDate") != null) {
            try {
                startDate = java.time.LocalDateTime.parse((String) arguments.get("startDate"));
            } catch (Exception e) {
                return "Error: Invalid start date format. Use ISO format: 2023-01-01T00:00:00";
            }
        }
        if (arguments.get("endDate") != null) {
            try {
                endDate = java.time.LocalDateTime.parse((String) arguments.get("endDate"));
            } catch (Exception e) {
                return "Error: Invalid end date format. Use ISO format: 2023-12-31T23:59:59";
            }
        }
        
        var reports = transactionReportService.getTransactionReport(startDate, endDate);
        
        return String.format("Transaction Report\n\n**Period:** %s to %s\n**Total Transactions:** %d\n**Status:** %s", 
                startDate.toLocalDate(), 
                endDate.toLocalDate(),
                reports.size(),
                reports.isEmpty() ? "No transactions found" : "Data successfully retrieved");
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
     * Create tools list / 创建工具列表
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
    
    // Schema creation methods / 模式创建方法
    private Map<String, Object> createProductQuerySchema() {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("id", Map.of("type", "string", "description", "Product ID"));
        properties.put("name", Map.of("type", "string", "description", "Product name (partial match)"));
        properties.put("category", Map.of("type", "string", "description", "Product category"));
        properties.put("status", Map.of("type", "string", "description", "Product status (ACTIVE, INACTIVE, DISCONTINUED)"));
        properties.put("minPrice", Map.of("type", "string", "description", "Minimum price"));
        properties.put("maxPrice", Map.of("type", "string", "description", "Maximum price"));
        properties.put("maxStock", Map.of("type", "string", "description", "Maximum stock quantity"));
        
        schema.put("properties", properties);
        return schema;
    }
    
    private Map<String, Object> createProductCreateSchema() {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("name", Map.of("type", "string", "description", "Product name (required)"));
        properties.put("description", Map.of("type", "string", "description", "Product description"));
        properties.put("price", Map.of("type", "string", "description", "Product price (required)"));
        properties.put("stockQuantity", Map.of("type", "string", "description", "Stock quantity"));
        properties.put("category", Map.of("type", "string", "description", "Product category"));
        properties.put("status", Map.of("type", "string", "description", "Product status (ACTIVE, INACTIVE, DISCONTINUED)"));
        
        schema.put("properties", properties);
        schema.put("required", Arrays.asList("name", "price"));
        return schema;
    }
    
    private Map<String, Object> createProductUpdateSchema() {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("id", Map.of("type", "string", "description", "Product ID (required)"));
        properties.put("name", Map.of("type", "string", "description", "Product name"));
        properties.put("description", Map.of("type", "string", "description", "Product description"));
        properties.put("price", Map.of("type", "string", "description", "Product price"));
        properties.put("stockQuantity", Map.of("type", "string", "description", "Stock quantity"));
        properties.put("category", Map.of("type", "string", "description", "Product category"));
        properties.put("status", Map.of("type", "string", "description", "Product status (ACTIVE, INACTIVE, DISCONTINUED)"));
        
        schema.put("properties", properties);
        schema.put("required", Arrays.asList("id"));
        return schema;
    }
    
    private Map<String, Object> createCustomerQuerySchema() {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("id", Map.of("type", "string", "description", "Customer ID"));
        properties.put("name", Map.of("type", "string", "description", "Customer name (partial match)"));
        properties.put("email", Map.of("type", "string", "description", "Customer email"));
        properties.put("phone", Map.of("type", "string", "description", "Customer phone"));
        properties.put("customerType", Map.of("type", "string", "description", "Customer type (INDIVIDUAL, BUSINESS, VIP)"));
        properties.put("status", Map.of("type", "string", "description", "Customer status (ACTIVE, INACTIVE, SUSPENDED)"));
        
        schema.put("properties", properties);
        return schema;
    }
    
    private Map<String, Object> createCustomerCreateSchema() {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("name", Map.of("type", "string", "description", "Customer name (required)"));
        properties.put("email", Map.of("type", "string", "description", "Customer email"));
        properties.put("phone", Map.of("type", "string", "description", "Customer phone"));
        properties.put("address", Map.of("type", "string", "description", "Customer address"));
        properties.put("customerType", Map.of("type", "string", "description", "Customer type (INDIVIDUAL, BUSINESS, VIP)"));
        properties.put("status", Map.of("type", "string", "description", "Customer status (ACTIVE, INACTIVE, SUSPENDED)"));
        
        schema.put("properties", properties);
        schema.put("required", Arrays.asList("name"));
        return schema;
    }
    
    private Map<String, Object> createCustomerUpdateSchema() {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("id", Map.of("type", "string", "description", "Customer ID (required)"));
        properties.put("name", Map.of("type", "string", "description", "Customer name"));
        properties.put("email", Map.of("type", "string", "description", "Customer email"));
        properties.put("phone", Map.of("type", "string", "description", "Customer phone"));
        properties.put("address", Map.of("type", "string", "description", "Customer address"));
        properties.put("customerType", Map.of("type", "string", "description", "Customer type (INDIVIDUAL, BUSINESS, VIP)"));
        properties.put("status", Map.of("type", "string", "description", "Customer status (ACTIVE, INACTIVE, SUSPENDED)"));
        
        schema.put("properties", properties);
        schema.put("required", Arrays.asList("id"));
        return schema;
    }
    
    private Map<String, Object> createOrderQuerySchema() {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("id", Map.of("type", "string", "description", "Order ID"));
        properties.put("orderNumber", Map.of("type", "string", "description", "Order number"));
        properties.put("customerId", Map.of("type", "string", "description", "Customer ID"));
        properties.put("status", Map.of("type", "string", "description", "Order status (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED)"));
        properties.put("paymentStatus", Map.of("type", "string", "description", "Payment status (PENDING, PAID, FAILED, REFUNDED)"));
        properties.put("startDate", Map.of("type", "string", "description", "Start date (ISO format: 2023-01-01T00:00:00)"));
        properties.put("endDate", Map.of("type", "string", "description", "End date (ISO format: 2023-12-31T23:59:59)"));
        
        schema.put("properties", properties);
        return schema;
    }
    
    private Map<String, Object> createOrderCreateSchema() {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("customerId", Map.of("type", "string", "description", "Customer ID (required)"));
        properties.put("shippingAddress", Map.of("type", "string", "description", "Shipping address"));
        properties.put("notes", Map.of("type", "string", "description", "Order notes"));
        properties.put("orderItems", Map.of(
            "type", "array", 
            "description", "Array of order items",
            "items", Map.of(
                "type", "object",
                "properties", Map.of(
                    "productId", Map.of("type", "string", "description", "Product ID"),
                    "quantity", Map.of("type", "integer", "description", "Quantity")
                ),
                "required", Arrays.asList("productId", "quantity")
            )
        ));
        
        schema.put("properties", properties);
        schema.put("required", Arrays.asList("customerId", "orderItems"));
        return schema;
    }
    
    private Map<String, Object> createOrderUpdateSchema() {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("id", Map.of("type", "string", "description", "Order ID (required)"));
        properties.put("status", Map.of("type", "string", "description", "Order status (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED)"));
        properties.put("paymentStatus", Map.of("type", "string", "description", "Payment status (PENDING, PAID, FAILED, REFUNDED)"));
        properties.put("shippingAddress", Map.of("type", "string", "description", "Shipping address"));
        properties.put("notes", Map.of("type", "string", "description", "Order notes"));
        
        schema.put("properties", properties);
        schema.put("required", Arrays.asList("id"));
        return schema;
    }
    
    private Map<String, Object> createReportSchema() {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("startDate", Map.of("type", "string", "description", "Start date (ISO format: 2023-01-01T00:00:00)"));
        properties.put("endDate", Map.of("type", "string", "description", "End date (ISO format: 2023-12-31T23:59:59)"));
        properties.put("reportType", Map.of("type", "string", "description", "Report type (transaction, sales, customer)"));
        
        schema.put("properties", properties);
        return schema;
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
