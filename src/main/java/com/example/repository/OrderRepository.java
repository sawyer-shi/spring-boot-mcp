package com.example.repository;

import com.example.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Order Repository Interface / 订单数据访问接口
 * 
 * Provides data access methods for Order entity.
 * 为订单实体提供数据访问方法。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Find order by order number / 根据订单编号查找订单
     * 
     * @param orderNumber order number / 订单编号
     * @return optional order / 可选订单
     */
    Optional<Order> findByOrderNumber(String orderNumber);
    
    /**
     * Find orders by customer ID / 根据客户ID查找订单
     * 
     * @param customerId customer ID / 客户ID
     * @return list of orders / 订单列表
     */
    List<Order> findByCustomerId(Long customerId);
    
    /**
     * Find orders by status / 根据状态查找订单
     * 
     * @param status order status / 订单状态
     * @return list of orders / 订单列表
     */
    List<Order> findByStatus(Order.OrderStatus status);
    
    /**
     * Find orders by payment status / 根据支付状态查找订单
     * 
     * @param paymentStatus payment status / 支付状态
     * @return list of orders / 订单列表
     */
    List<Order> findByPaymentStatus(Order.PaymentStatus paymentStatus);
    
    /**
     * Find orders created between dates / 查找在指定日期范围内创建的订单
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return list of orders / 订单列表
     */
    List<Order> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find orders with total amount greater than specified value / 查找总金额大于指定值的订单
     * 
     * @param totalAmount minimum total amount / 最小总金额
     * @return list of orders / 订单列表
     */
    List<Order> findByTotalAmountGreaterThan(BigDecimal totalAmount);
    
    /**
     * Find orders with total amount between range / 查找总金额在指定范围内的订单
     * 
     * @param minAmount minimum amount / 最小金额
     * @param maxAmount maximum amount / 最大金额
     * @return list of orders / 订单列表
     */
    List<Order> findByTotalAmountBetween(BigDecimal minAmount, BigDecimal maxAmount);
    
    /**
     * Find recent orders (last 30 days) / 查找最近的订单（最近30天）
     * 
     * @param date date 30 days ago / 30天前的日期
     * @return list of orders / 订单列表
     */
    List<Order> findByOrderDateAfterOrderByOrderDateDesc(LocalDateTime date);
    
    /**
     * Find orders by customer and status / 根据客户和状态查找订单
     * 
     * @param customerId customer ID / 客户ID
     * @param status order status / 订单状态
     * @return list of orders / 订单列表
     */
    List<Order> findByCustomerIdAndStatus(Long customerId, Order.OrderStatus status);
    
    /**
     * Count orders by status / 根据状态统计订单数量
     * 
     * @param status order status / 订单状态
     * @return count of orders / 订单数量
     */
    long countByStatus(Order.OrderStatus status);
    
    /**
     * Count orders by payment status / 根据支付状态统计订单数量
     * 
     * @param paymentStatus payment status / 支付状态
     * @return count of orders / 订单数量
     */
    long countByPaymentStatus(Order.PaymentStatus paymentStatus);
    
    /**
     * Get total revenue for a date range / 获取指定日期范围内的总收入
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return total revenue / 总收入
     */
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate AND o.paymentStatus = 'PAID'")
    BigDecimal getTotalRevenueByDateRange(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);
    
    /**
     * Get orders with customer information for reports / 获取包含客户信息的订单用于报表
     * 
     * @return list of orders with customer info / 包含客户信息的订单列表
     */
    @Query("SELECT o FROM Order o JOIN FETCH o.customer c ORDER BY o.orderDate DESC")
    List<Order> findAllWithCustomer();
    
    /**
     * Find top customers by order value / 查找按订单价值排序的顶级客户
     * 
     * @param limit maximum number of results / 最大结果数量
     * @return list of orders / 订单列表
     */
    @Query("SELECT o FROM Order o JOIN FETCH o.customer c WHERE o.paymentStatus = 'PAID' ORDER BY o.totalAmount DESC")
    List<Order> findTopOrdersByValue(@Param("limit") int limit);
    
    /**
     * Find orders by shipping address containing keyword / 根据收货地址关键字查找订单
     * 
     * @param address address keyword / 地址关键字
     * @return list of orders / 订单列表
     */
    List<Order> findByShippingAddressContainingIgnoreCase(String address);
    
    /**
     * Check if order exists by order number / 根据订单编号检查订单是否存在
     * 
     * @param orderNumber order number / 订单编号
     * @return true if exists / 如果存在返回true
     */
    boolean existsByOrderNumber(String orderNumber);
    
    /**
     * Get monthly sales summary / 获取月度销售汇总
     * 
     * @param year year / 年份
     * @param month month / 月份
     * @return total sales amount / 总销售金额
     */
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE " +
           "YEAR(o.orderDate) = :year AND MONTH(o.orderDate) = :month AND o.paymentStatus = 'PAID'")
    BigDecimal getMonthlySales(@Param("year") int year, @Param("month") int month);
    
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
    @Query("SELECT o FROM Order o WHERE " +
           "(:customerId IS NULL OR o.customer.id = :customerId) AND " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:paymentStatus IS NULL OR o.paymentStatus = :paymentStatus) AND " +
           "(:startDate IS NULL OR o.orderDate >= :startDate) AND " +
           "(:endDate IS NULL OR o.orderDate <= :endDate) " +
           "ORDER BY o.orderDate DESC")
    List<Order> searchOrders(@Param("customerId") Long customerId,
                           @Param("status") Order.OrderStatus status,
                           @Param("paymentStatus") Order.PaymentStatus paymentStatus,
                           @Param("startDate") LocalDateTime startDate,
                           @Param("endDate") LocalDateTime endDate);
}
