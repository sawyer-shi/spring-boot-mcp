package com.example.service;

import com.example.entity.Customer;
import com.example.entity.Order;
import com.example.entity.Order.OrderStatus;
import com.example.entity.Order.PaymentStatus;
import com.example.entity.OrderItem;
import com.example.entity.Product;
import com.example.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Order Service / 订单服务类
 * 
 * Handles business logic for Order operations.
 * 处理订单操作的业务逻辑。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Service
@Transactional
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final ProductService productService;
    
    @Autowired
    public OrderService(OrderRepository orderRepository, 
                       CustomerService customerService,
                       ProductService productService) {
        this.orderRepository = orderRepository;
        this.customerService = customerService;
        this.productService = productService;
    }
    
    /**
     * Get all orders / 获取所有订单
     * 
     * @return list of all orders / 所有订单列表
     */
    @Cacheable(value = "orders", key = "'all'")
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    /**
     * Get order by ID / 根据ID获取订单
     * 
     * @param id order ID / 订单ID
     * @return optional order / 可选订单
     */
    @Cacheable(value = "orders", key = "#id")
    @Transactional(readOnly = true)
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }
    
    /**
     * Create new order / 创建新订单
     * 
     * @param order order to create / 要创建的订单
     * @return created order / 创建的订单
     * @throws RuntimeException if customer not found / 如果客户未找到
     */
    @CacheEvict(value = "orders", allEntries = true)
    public Order createOrder(Order order) {
        // Validate customer exists / 验证客户是否存在
        if (order.getCustomer() != null && order.getCustomer().getId() != null) {
            Customer customer = customerService.getCustomerById(order.getCustomer().getId())
                    .orElseThrow(() -> new RuntimeException("Customer not found with id: " + order.getCustomer().getId()));
            order.setCustomer(customer);
        }
        
        // Validate and process order items / 验证并处理订单项目
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            for (OrderItem item : order.getOrderItems()) {
                if (item.getProduct() != null && item.getProduct().getId() != null) {
                    Product product = productService.getProductById(item.getProduct().getId())
                            .orElseThrow(() -> new RuntimeException("Product not found with id: " + item.getProduct().getId()));
                    
                    // Check stock availability / 检查库存可用性
                    if (product.getStockQuantity() < item.getQuantity()) {
                        throw new RuntimeException("Insufficient stock for product: " + product.getName() + 
                                                 ". Available: " + product.getStockQuantity() + 
                                                 ", Required: " + item.getQuantity());
                    }
                    
                    item.setProduct(product);
                    item.setUnitPrice(product.getPrice());
                    item.setOrder(order);
                    
                    // Update product stock / 更新商品库存
                    product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
                    productService.updateProductStock(product.getId(), product.getStockQuantity());
                }
            }
        }
        
        return orderRepository.save(order);
    }
    
    /**
     * Update existing order / 更新现有订单
     * 
     * @param id order ID / 订单ID
     * @param orderDetails updated order details / 更新的订单详情
     * @return updated order / 更新的订单
     * @throws RuntimeException if order not found / 如果订单未找到
     */
    @CacheEvict(value = "orders", key = "#id")
    public Order updateOrder(Long id, Order orderDetails) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        
        // Update order fields (only non-null values) / 更新订单字段（仅非空值）
        if (orderDetails.getStatus() != null) {
            order.setStatus(orderDetails.getStatus());
        }
        if (orderDetails.getPaymentStatus() != null) {
            order.setPaymentStatus(orderDetails.getPaymentStatus());
        }
        if (orderDetails.getShippingAddress() != null) {
            order.setShippingAddress(orderDetails.getShippingAddress());
        }
        if (orderDetails.getNotes() != null) {
            order.setNotes(orderDetails.getNotes());
        }
        
        return orderRepository.save(order);
    }
    
    /**
     * Update order fields from parameters map / 从参数映射更新订单字段
     * 
     * @param id order ID / 订单ID
     * @param fields map of fields to update / 要更新的字段映射
     * @return updated order / 更新的订单
     * @throws RuntimeException if order not found / 如果订单未找到
     */
    @CacheEvict(value = "orders", key = "#id")
    public Order updateOrderFields(Long id, Map<String, Object> fields) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        
        // Update only provided fields / 只更新提供的字段
        if (fields.get("status") != null) {
            try {
                OrderStatus newStatus = OrderStatus.valueOf(((String) fields.get("status")).toUpperCase());
                
                // If cancelling order, restore stock / 如果取消订单，恢复库存
                if (newStatus == OrderStatus.CANCELLED && order.getStatus() != OrderStatus.CANCELLED) {
                    for (OrderItem item : order.getOrderItems()) {
                        Product product = item.getProduct();
                        product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                        productService.updateProductStock(product.getId(), product.getStockQuantity());
                    }
                }
                
                order.setStatus(newStatus);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid status. Valid values: PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED");
            }
        }
        if (fields.get("paymentStatus") != null) {
            try {
                order.setPaymentStatus(PaymentStatus.valueOf(((String) fields.get("paymentStatus")).toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid payment status. Valid values: PENDING, PAID, FAILED, REFUNDED");
            }
        }
        if (fields.get("shippingAddress") != null) {
            order.setShippingAddress((String) fields.get("shippingAddress"));
        }
        if (fields.get("notes") != null) {
            order.setNotes((String) fields.get("notes"));
        }
        
        return orderRepository.save(order);
    }
    
    /**
     * Delete order / 删除订单
     * 
     * @param id order ID / 订单ID
     * @throws RuntimeException if order not found / 如果订单未找到
     */
    @CacheEvict(value = "orders", key = "#id")
    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        
        // Restore product stock if order is being cancelled / 如果订单被取消，恢复商品库存
        if (order.getStatus() != Order.OrderStatus.CANCELLED) {
            for (OrderItem item : order.getOrderItems()) {
                Product product = item.getProduct();
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productService.updateProductStock(product.getId(), product.getStockQuantity());
            }
        }
        
        orderRepository.deleteById(id);
    }
    
    /**
     * Get order by order number / 根据订单编号获取订单
     * 
     * @param orderNumber order number / 订单编号
     * @return optional order / 可选订单
     */
    @Transactional(readOnly = true)
    public Optional<Order> getOrderByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }
    
    /**
     * Get orders by customer ID / 根据客户ID获取订单
     * 
     * @param customerId customer ID / 客户ID
     * @return list of orders / 订单列表
     */
    @Transactional(readOnly = true)
    public List<Order> getOrdersByCustomerId(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
    
    /**
     * Get orders by status / 根据状态获取订单
     * 
     * @param status order status / 订单状态
     * @return list of orders / 订单列表
     */
    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
    
    /**
     * Get orders by payment status / 根据支付状态获取订单
     * 
     * @param paymentStatus payment status / 支付状态
     * @return list of orders / 订单列表
     */
    @Transactional(readOnly = true)
    public List<Order> getOrdersByPaymentStatus(Order.PaymentStatus paymentStatus) {
        return orderRepository.findByPaymentStatus(paymentStatus);
    }
    
    /**
     * Get orders in date range / 获取指定日期范围内的订单
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return list of orders / 订单列表
     */
    @Transactional(readOnly = true)
    public List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByOrderDateBetween(startDate, endDate);
    }
    
    /**
     * Update order status / 更新订单状态
     * 
     * @param id order ID / 订单ID
     * @param status new status / 新状态
     * @return updated order / 更新的订单
     * @throws RuntimeException if order not found / 如果订单未找到
     */
    @CacheEvict(value = "orders", key = "#id")
    public Order updateOrderStatus(Long id, Order.OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        
        // If cancelling order, restore stock / 如果取消订单，恢复库存
        if (status == Order.OrderStatus.CANCELLED && order.getStatus() != Order.OrderStatus.CANCELLED) {
            for (OrderItem item : order.getOrderItems()) {
                Product product = item.getProduct();
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productService.updateProductStock(product.getId(), product.getStockQuantity());
            }
        }
        
        order.setStatus(status);
        return orderRepository.save(order);
    }
    
    /**
     * Update payment status / 更新支付状态
     * 
     * @param id order ID / 订单ID
     * @param paymentStatus new payment status / 新支付状态
     * @return updated order / 更新的订单
     * @throws RuntimeException if order not found / 如果订单未找到
     */
    @CacheEvict(value = "orders", key = "#id")
    public Order updatePaymentStatus(Long id, Order.PaymentStatus paymentStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        
        order.setPaymentStatus(paymentStatus);
        return orderRepository.save(order);
    }
    
    /**
     * Get total revenue for date range / 获取指定日期范围内的总收入
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return total revenue / 总收入
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenue(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.getTotalRevenueByDateRange(startDate, endDate);
    }
    
    /**
     * Get monthly sales / 获取月度销售额
     * 
     * @param year year / 年份
     * @param month month / 月份
     * @return monthly sales amount / 月度销售金额
     */
    @Transactional(readOnly = true)
    public BigDecimal getMonthlySales(int year, int month) {
        return orderRepository.getMonthlySales(year, month);
    }
    
    /**
     * Search orders by multiple criteria / 根据多个条件搜索订单
     * 
     * @param customerId customer ID / 客户ID
     * @param status order status / 订单状态
     * @param paymentStatus payment status / 支付状态
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return list of orders / 订单列表
     */
    @Transactional(readOnly = true)
    public List<Order> searchOrders(Long customerId, Order.OrderStatus status, 
                                   Order.PaymentStatus paymentStatus, 
                                   LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.searchOrders(customerId, status, paymentStatus, startDate, endDate);
    }
    
    /**
     * Check if order exists / 检查订单是否存在
     * 
     * @param id order ID / 订单ID
     * @return true if exists / 如果存在返回true
     */
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return orderRepository.existsById(id);
    }
    
    /**
     * Get order count by status / 根据状态获取订单数量
     * 
     * @param status order status / 订单状态
     * @return count of orders / 订单数量
     */
    @Transactional(readOnly = true)
    public long getOrderCountByStatus(Order.OrderStatus status) {
        return orderRepository.countByStatus(status);
    }
    
    /**
     * Query orders with dynamic parameters / 使用动态参数查询订单
     * 
     * @param queryParams map of query parameters / 查询参数映射
     * @return list of orders matching criteria / 符合条件的订单列表
     */
    @Transactional(readOnly = true)
    public List<Order> queryOrders(Map<String, Object> queryParams) {
        if (queryParams == null || queryParams.isEmpty()) {
            return getAllOrders();
        }
        
        // Extract parameters / 提取参数
        Long id = queryParams.get("id") != null ? Long.valueOf(queryParams.get("id").toString()) : null;
        String orderNumber = (String) queryParams.get("orderNumber");
        Long customerId = queryParams.get("customerId") != null ? Long.valueOf(queryParams.get("customerId").toString()) : null;
        String statusStr = (String) queryParams.get("status");
        String paymentStatusStr = (String) queryParams.get("paymentStatus");
        String shippingAddress = (String) queryParams.get("shippingAddress");
        String notes = (String) queryParams.get("notes");
        String totalAmountStr = (String) queryParams.get("totalAmount");
        String startDateStr = (String) queryParams.get("startDate");
        String endDateStr = (String) queryParams.get("endDate");
        
        // Convert enum strings / 转换枚举字符串
        Order.OrderStatus status = null;
        if (statusStr != null) {
            try {
                status = Order.OrderStatus.valueOf(statusStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Invalid enum value, ignore / 无效枚举值，忽略
            }
        }
        
        Order.PaymentStatus paymentStatus = null;
        if (paymentStatusStr != null) {
            try {
                paymentStatus = Order.PaymentStatus.valueOf(paymentStatusStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Invalid enum value, ignore / 无效枚举值，忽略
            }
        }
        
        // Parse date range / 解析日期范围
        LocalDateTime startDate = null;
        LocalDateTime endDate = null;
        if (startDateStr != null && endDateStr != null) {
            try {
                startDate = LocalDateTime.parse(startDateStr);
                endDate = LocalDateTime.parse(endDateStr);
            } catch (Exception e) {
                // Invalid date format, ignore / 无效日期格式，忽略
            }
        }
        
        // If ID is provided, return specific order / 如果提供了ID，返回特定订单
        if (id != null) {
            Optional<Order> order = getOrderById(id);
            return order.map(List::of).orElse(List.of());
        }
        
        // Handle order number query / 处理订单编号查询
        if (orderNumber != null) {
            Optional<Order> order = getOrderByOrderNumber(orderNumber);
            return order.map(List::of).orElse(List.of());
        }
        
        // Use existing search method for complex queries / 使用现有搜索方法进行复杂查询
        if (customerId != null || status != null || paymentStatus != null || 
            (startDate != null && endDate != null)) {
            return searchOrders(customerId, status, paymentStatus, startDate, endDate);
        }
        
        // Handle individual field queries / 处理单个字段查询
        if (customerId != null) {
            return getOrdersByCustomerId(customerId);
        }
        
        if (status != null) {
            return getOrdersByStatus(status);
        }
        
        if (paymentStatus != null) {
            return getOrdersByPaymentStatus(paymentStatus);
        }
        
        if (startDate != null && endDate != null) {
            return getOrdersByDateRange(startDate, endDate);
        }
        
        // Return all if no specific criteria / 如果没有特定条件则返回全部
        return getAllOrders();
    }
}
