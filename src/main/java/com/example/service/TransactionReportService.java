package com.example.service;

import com.example.dto.TransactionReportDto;
import com.example.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Transaction Report Service / 交易统计报表服务类
 * 
 * Handles business logic for transaction reporting with wide table queries.
 * 处理交易报表的业务逻辑，使用宽表查询。
 * 
 * @author Spring Boot MCP
 * @version 1.0.0
 */
@Service
@Transactional(readOnly = true)
public class TransactionReportService {
    
    private final OrderRepository orderRepository;
    private final EntityManager entityManager;
    
    @Autowired
    public TransactionReportService(OrderRepository orderRepository, EntityManager entityManager) {
        this.orderRepository = orderRepository;
        this.entityManager = entityManager;
    }
    
    /**
     * Get comprehensive transaction report / 获取综合交易报表
     * 
     * This method performs a wide table query joining Product, Customer, and Order data.
     * 此方法执行宽表查询，连接商品、客户和订单数据。
     * 
     * @param startDate start date for report / 报表开始日期
     * @param endDate end date for report / 报表结束日期
     * @return list of transaction report data / 交易报表数据列表
     */
    @Cacheable(value = "transactionReports", key = "#startDate.toString() + '_' + #endDate.toString()")
    public List<TransactionReportDto> getTransactionReport(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = """
            SELECT 
                o.id AS orderId,
                o.order_number AS orderNumber,
                o.order_date AS orderDate,
                o.total_amount AS orderTotalAmount,
                o.status AS orderStatus,
                o.payment_status AS paymentStatus,
                c.id AS customerId,
                c.name AS customerName,
                c.email AS customerEmail,
                c.phone AS customerPhone,
                c.customer_type AS customerType,
                c.status AS customerStatus,
                p.id AS productId,
                p.name AS productName,
                p.category AS productCategory,
                p.price AS productPrice,
                oi.quantity AS orderQuantity,
                oi.unit_price AS orderUnitPrice,
                oi.subtotal AS orderItemSubtotal
            FROM orders o
            INNER JOIN customers c ON o.customer_id = c.id
            INNER JOIN order_items oi ON o.id = oi.order_id
            INNER JOIN products p ON oi.product_id = p.id
            WHERE o.order_date BETWEEN :startDate AND :endDate
            ORDER BY o.order_date DESC, o.id, oi.id
            """;
        
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        
        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();
        
        List<TransactionReportDto> reportList = new ArrayList<>();
        for (Object[] row : results) {
            TransactionReportDto dto = new TransactionReportDto();
            
            // Order information / 订单信息
            dto.setOrderId(((Number) row[0]).longValue());
            dto.setOrderNumber((String) row[1]);
            dto.setOrderDate(((java.sql.Timestamp) row[2]).toLocalDateTime());
            dto.setOrderTotalAmount((BigDecimal) row[3]);
            dto.setOrderStatus((String) row[4]);
            dto.setPaymentStatus((String) row[5]);
            
            // Customer information / 客户信息
            dto.setCustomerId(((Number) row[6]).longValue());
            dto.setCustomerName((String) row[7]);
            dto.setCustomerEmail((String) row[8]);
            dto.setCustomerPhone((String) row[9]);
            dto.setCustomerType((String) row[10]);
            dto.setCustomerStatus((String) row[11]);
            
            // Product information / 商品信息
            dto.setProductId(((Number) row[12]).longValue());
            dto.setProductName((String) row[13]);
            dto.setProductCategory((String) row[14]);
            dto.setProductPrice((BigDecimal) row[15]);
            
            // Order item information / 订单项目信息
            dto.setOrderQuantity((Integer) row[16]);
            dto.setOrderUnitPrice((BigDecimal) row[17]);
            dto.setOrderItemSubtotal((BigDecimal) row[18]);
            
            reportList.add(dto);
        }
        
        return reportList;
    }
    
    /**
     * Get sales summary by category / 根据类别获取销售汇总
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return category sales summary / 类别销售汇总
     */
    @Cacheable(value = "categorySales", key = "#startDate.toString() + '_' + #endDate.toString()")
    public List<Object[]> getSalesByCategory(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = """
            SELECT 
                p.category AS productCategory,
                COUNT(DISTINCT o.id) AS totalOrders,
                SUM(oi.quantity) AS totalQuantitySold,
                SUM(oi.subtotal) AS totalRevenue,
                AVG(oi.unit_price) AS averagePrice
            FROM orders o
            INNER JOIN order_items oi ON o.id = oi.order_id
            INNER JOIN products p ON oi.product_id = p.id
            WHERE o.order_date BETWEEN :startDate AND :endDate
                AND o.payment_status = 'PAID'
            GROUP BY p.category
            ORDER BY totalRevenue DESC
            """;
        
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        
        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();
        return results;
    }
    
    /**
     * Get customer sales summary / 获取客户销售汇总
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return customer sales summary / 客户销售汇总
     */
    @Cacheable(value = "customerSales", key = "#startDate.toString() + '_' + #endDate.toString()")
    public List<Object[]> getSalesByCustomer(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = """
            SELECT 
                c.id AS customerId,
                c.name AS customerName,
                c.customer_type AS customerType,
                COUNT(DISTINCT o.id) AS totalOrders,
                SUM(o.total_amount) AS totalSpent,
                AVG(o.total_amount) AS averageOrderValue,
                MAX(o.order_date) AS lastOrderDate
            FROM orders o
            INNER JOIN customers c ON o.customer_id = c.id
            WHERE o.order_date BETWEEN :startDate AND :endDate
                AND o.payment_status = 'PAID'
            GROUP BY c.id, c.name, c.customer_type
            ORDER BY totalSpent DESC
            """;
        
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        
        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();
        return results;
    }
    
    /**
     * Get top selling products / 获取最畅销商品
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @param limit maximum number of results / 最大结果数量
     * @return top selling products / 最畅销商品
     */
    @Cacheable(value = "topProducts", key = "#startDate.toString() + '_' + #endDate.toString() + '_' + #limit")
    public List<Object[]> getTopSellingProducts(LocalDateTime startDate, LocalDateTime endDate, int limit) {
        String sql = """
            SELECT 
                p.id AS productId,
                p.name AS productName,
                p.category AS productCategory,
                p.price AS currentPrice,
                SUM(oi.quantity) AS totalQuantitySold,
                SUM(oi.subtotal) AS totalRevenue,
                COUNT(DISTINCT o.id) AS totalOrders,
                AVG(oi.unit_price) AS averageSellPrice
            FROM orders o
            INNER JOIN order_items oi ON o.id = oi.order_id
            INNER JOIN products p ON oi.product_id = p.id
            WHERE o.order_date BETWEEN :startDate AND :endDate
                AND o.payment_status = 'PAID'
            GROUP BY p.id, p.name, p.category, p.price
            ORDER BY totalQuantitySold DESC
            LIMIT :limit
            """;
        
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        query.setParameter("limit", limit);
        
        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();
        return results;
    }
    
    /**
     * Get monthly sales trend / 获取月度销售趋势
     * 
     * @param year year / 年份
     * @return monthly sales data / 月度销售数据
     */
    @Cacheable(value = "monthlySales", key = "#year")
    public List<Object[]> getMonthlySalesTrend(int year) {
        String sql = """
            SELECT 
                MONTH(o.order_date) AS month,
                COUNT(DISTINCT o.id) AS totalOrders,
                SUM(o.total_amount) AS totalRevenue,
                COUNT(DISTINCT o.customer_id) AS uniqueCustomers,
                AVG(o.total_amount) AS averageOrderValue
            FROM orders o
            WHERE YEAR(o.order_date) = :year
                AND o.payment_status = 'PAID'
            GROUP BY MONTH(o.order_date)
            ORDER BY month
            """;
        
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("year", year);
        
        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();
        return results;
    }
    
    /**
     * Get order status distribution / 获取订单状态分布
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return order status distribution / 订单状态分布
     */
    public List<Object[]> getOrderStatusDistribution(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = """
            SELECT 
                o.status AS orderStatus,
                COUNT(*) AS orderCount,
                SUM(o.total_amount) AS totalAmount,
                AVG(o.total_amount) AS averageAmount
            FROM orders o
            WHERE o.order_date BETWEEN :startDate AND :endDate
            GROUP BY o.status
            ORDER BY orderCount DESC
            """;
        
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        
        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();
        return results;
    }
    
    /**
     * Get payment status distribution / 获取支付状态分布
     * 
     * @param startDate start date / 开始日期
     * @param endDate end date / 结束日期
     * @return payment status distribution / 支付状态分布
     */
    public List<Object[]> getPaymentStatusDistribution(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = """
            SELECT 
                o.payment_status AS paymentStatus,
                COUNT(*) AS orderCount,
                SUM(o.total_amount) AS totalAmount,
                AVG(o.total_amount) AS averageAmount
            FROM orders o
            WHERE o.order_date BETWEEN :startDate AND :endDate
            GROUP BY o.payment_status
            ORDER BY orderCount DESC
            """;
        
        Query query = entityManager.createNativeQuery(sql);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        
        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();
        return results;
    }
}
