package com.example.controller;

import com.example.annotation.RequireAuth;
import com.example.entity.Order;
import com.example.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Order Controller / 订单控制器
 * 
 * Handles HTTP requests for Order operations.
 * 处理订单操作的HTTP请求。
 * 
 * Provides 3 endpoints: Query, Create, Update
 * 提供3个端点：查询、创建、更新
 * 
 * @RequireAuth Applied to secure all order operations
 * @RequireAuth 应用于保护所有订单操作
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@RequireAuth("Order Management Access")
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    
    private final OrderService orderService;
    
    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    /**
     * 7. Order Query API / 订单查询接口
     * 
     * Get all orders or search by various criteria
     * 获取所有订单或根据各种条件搜索
     * 
     * @param id order ID (optional) / 订单ID（可选）
     * @param orderNumber order number (optional) / 订单编号（可选）
     * @param customerId customer ID (optional) / 客户ID（可选）
     * @param status order status (optional) / 订单状态（可选）
     * @param paymentStatus payment status (optional) / 支付状态（可选）
     * @param startDate start date (optional) / 开始日期（可选）
     * @param endDate end date (optional) / 结束日期（可选）
     * @return list of orders / 订单列表
     */
    @GetMapping
    public ResponseEntity<List<Order>> queryOrders(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String orderNumber,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Order.OrderStatus status,
            @RequestParam(required = false) Order.PaymentStatus paymentStatus,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        try {
            List<Order> orders;
            
            if (id != null) {
                // Query by ID / 根据ID查询
                Optional<Order> order = orderService.getOrderById(id);
                orders = order.map(List::of).orElse(List.of());
            } else if (orderNumber != null) {
                // Query by order number / 根据订单编号查询
                Optional<Order> order = orderService.getOrderByOrderNumber(orderNumber);
                orders = order.map(List::of).orElse(List.of());
            } else if (customerId != null) {
                // Query by customer ID / 根据客户ID查询
                orders = orderService.getOrdersByCustomerId(customerId);
            } else if (status != null) {
                // Filter by status / 根据状态筛选
                orders = orderService.getOrdersByStatus(status);
            } else if (paymentStatus != null) {
                // Filter by payment status / 根据支付状态筛选
                orders = orderService.getOrdersByPaymentStatus(paymentStatus);
            } else if (startDate != null && endDate != null) {
                // Filter by date range / 根据日期范围筛选
                LocalDateTime start = LocalDateTime.parse(startDate);
                LocalDateTime end = LocalDateTime.parse(endDate);
                orders = orderService.getOrdersByDateRange(start, end);
            } else {
                // Get all orders / 获取所有订单
                orders = orderService.getAllOrders();
            }
            
            return ResponseEntity.ok(orders);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get order by ID / 根据ID获取订单
     * 
     * @param id order ID / 订单ID
     * @return order or 404 if not found / 订单或404未找到
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        try {
            Optional<Order> order = orderService.getOrderById(id);
            return order.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 8. Order Create API / 订单创建接口
     * 
     * Create a new order
     * 创建新订单
     * 
     * @param order order data to create / 要创建的订单数据
     * @return created order / 创建的订单
     */
    @PostMapping
    public ResponseEntity<Order> createOrder(@Valid @RequestBody Order order) {
        try {
            Order createdOrder = orderService.createOrder(order);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 9. Order Update API / 订单更新接口
     * 
     * Update an existing order
     * 更新现有订单
     * 
     * @param id order ID / 订单ID
     * @param orderDetails updated order data / 更新的订单数据
     * @return updated order / 更新的订单
     */
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(@PathVariable Long id, 
                                           @Valid @RequestBody Order orderDetails) {
        try {
            Order updatedOrder = orderService.updateOrder(id, orderDetails);
            return ResponseEntity.ok(updatedOrder);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Update order status / 更新订单状态
     * 
     * @param id order ID / 订单ID
     * @param status new status / 新状态
     * @return updated order / 更新的订单
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable Long id, 
                                                  @RequestParam Order.OrderStatus status) {
        try {
            Order updatedOrder = orderService.updateOrderStatus(id, status);
            return ResponseEntity.ok(updatedOrder);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Update payment status / 更新支付状态
     * 
     * @param id order ID / 订单ID
     * @param paymentStatus new payment status / 新支付状态
     * @return updated order / 更新的订单
     */
    @PatchMapping("/{id}/payment-status")
    public ResponseEntity<Order> updatePaymentStatus(@PathVariable Long id, 
                                                    @RequestParam Order.PaymentStatus paymentStatus) {
        try {
            Order updatedOrder = orderService.updatePaymentStatus(id, paymentStatus);
            return ResponseEntity.ok(updatedOrder);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Search orders by multiple criteria / 根据多个条件搜索订单
     * 
     * @param customerId customer ID (optional) / 客户ID（可选）
     * @param status order status (optional) / 订单状态（可选）
     * @param paymentStatus payment status (optional) / 支付状态（可选）
     * @param startDate start date (optional) / 开始日期（可选）
     * @param endDate end date (optional) / 结束日期（可选）
     * @return list of orders / 订单列表
     */
    @GetMapping("/search")
    public ResponseEntity<List<Order>> searchOrders(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Order.OrderStatus status,
            @RequestParam(required = false) Order.PaymentStatus paymentStatus,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        try {
            LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : null;
            LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : null;
            
            List<Order> orders = orderService.searchOrders(customerId, status, paymentStatus, start, end);
            return ResponseEntity.ok(orders);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Get total revenue for date range / 获取指定日期范围内的总收入
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return total revenue / 总收入
     */
    @GetMapping("/revenue")
    public ResponseEntity<BigDecimal> getTotalRevenue(@RequestParam String startDate,
                                                     @RequestParam String endDate) {
        try {
            LocalDateTime start = LocalDateTime.parse(startDate);
            LocalDateTime end = LocalDateTime.parse(endDate);
            BigDecimal revenue = orderService.getTotalRevenue(start, end);
            return ResponseEntity.ok(revenue);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Get monthly sales / 获取月度销售额
     * 
     * @param year year / 年份
     * @param month month / 月份
     * @return monthly sales amount / 月度销售金额
     */
    @GetMapping("/monthly-sales")
    public ResponseEntity<BigDecimal> getMonthlySales(@RequestParam int year,
                                                     @RequestParam int month) {
        try {
            BigDecimal sales = orderService.getMonthlySales(year, month);
            return ResponseEntity.ok(sales);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Delete order / 删除订单
     * 
     * @param id order ID / 订单ID
     * @return success response / 成功响应
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        try {
            orderService.deleteOrder(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
