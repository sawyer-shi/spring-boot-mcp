package com.example.service;

import com.example.entity.Customer;
import com.example.entity.Order;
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
        
        // Update order fields / 更新订单字段
        order.setStatus(orderDetails.getStatus());
        order.setPaymentStatus(orderDetails.getPaymentStatus());
        order.setShippingAddress(orderDetails.getShippingAddress());
        order.setNotes(orderDetails.getNotes());
        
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
}
